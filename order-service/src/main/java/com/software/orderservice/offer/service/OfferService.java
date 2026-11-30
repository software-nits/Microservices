package com.software.orderservice.offer.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.software.orderservice.offer.dto.ApplicableOffer;
import com.software.orderservice.offer.dto.UserEligibility;
import com.software.orderservice.offer.exception.OfferDependencyException;
import com.software.orderservice.offer.model.OfferCampaign;
import com.software.orderservice.offer.repository.OfferCampaignRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class OfferService {
    private static final Logger logger = LoggerFactory.getLogger(OfferService.class);

    private final OfferCampaignRepository campaignRepository;
    private final RestTemplate restTemplate;
    private final String eligibilityServiceUrl;
    private final Cache<Long, UserEligibility> eligibilityCache;

    private volatile Map<String, List<OfferCampaign>> campaignsByProduct;

    public OfferService(
            OfferCampaignRepository campaignRepository,
            RestTemplate restTemplate,
            @Value("${eligibility-service.url}") String eligibilityServiceUrl,
            @Value("${offers.eligibility-cache-ttl-seconds:30}") long eligibilityCacheTtlSeconds,
            @Value("${offers.eligibility-cache-max-size:100000}") long eligibilityCacheMaxSize) {
        this.campaignRepository = campaignRepository;
        this.restTemplate = restTemplate;
        this.eligibilityServiceUrl = eligibilityServiceUrl;
        this.eligibilityCache = Caffeine.newBuilder()
                .expireAfterWrite(eligibilityCacheTtlSeconds, TimeUnit.SECONDS)
                .maximumSize(eligibilityCacheMaxSize)
                .build();
    }

    public List<ApplicableOffer> getApplicableOffers(Long userId, String productId) {
        if (userId == null || userId <= 0 || productId == null || productId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "user_id and product_id must be provided");
        }

        Instant now = Instant.now();
        List<OfferCampaign> campaigns = currentCampaigns().getOrDefault(productId, Collections.emptyList()).stream()
                .filter(campaign -> isCurrentlyActive(campaign, now))
                .toList();
        if (campaigns.isEmpty()) {
            return Collections.emptyList();
        }

        UserEligibility eligibility = eligibilityCache.get(userId, this::fetchEligibility);
        return campaigns.stream()
                .filter(campaign -> isEligible(campaign, eligibility))
                .map(campaign -> new ApplicableOffer(
                        campaign.getId(),
                        campaign.getOfferType(),
                        campaign.getTitle(),
                        campaign.getDescription()))
                .collect(Collectors.toList());
    }

    @PostConstruct
    public void loadInitialCampaigns() {
        refreshCampaigns();
    }

    @Scheduled(fixedDelayString = "${offers.campaign-refresh-ms:1000}")
    public void refreshCampaigns() {
        try {
            Map<String, List<OfferCampaign>> refreshed = new HashMap<>();
            for (OfferCampaign campaign : campaignRepository.findByActiveTrue()) {
                refreshed.computeIfAbsent(campaign.getProductId(), key -> new ArrayList<>()).add(campaign);
            }
            Map<String, List<OfferCampaign>> immutableSnapshot = new HashMap<>();
            refreshed.forEach((productId, campaigns) ->
                    immutableSnapshot.put(productId, List.copyOf(campaigns)));
            campaignsByProduct = Collections.unmodifiableMap(immutableSnapshot);
        } catch (DataAccessException exception) {
            logger.warn("Unable to refresh offer campaigns from MySQL", exception);
            if (campaignsByProduct == null) {
                throw new OfferDependencyException("Offer campaigns are temporarily unavailable", exception);
            }
        }
    }

    private UserEligibility fetchEligibility(Long userId) {
        try {
            UserEligibility eligibility = restTemplate.getForObject(
                    eligibilityServiceUrl, UserEligibility.class, userId);
            if (eligibility == null || eligibility.getPastPurchasedAmount() == null) {
                throw new OfferDependencyException("Service Y returned incomplete user eligibility");
            }
            return eligibility;
        } catch (RestClientException exception) {
            throw new OfferDependencyException("User eligibility service is temporarily unavailable", exception);
        }
    }

    private Map<String, List<OfferCampaign>> currentCampaigns() {
        Map<String, List<OfferCampaign>> snapshot = campaignsByProduct;
        if (snapshot == null) {
            synchronized (this) {
                snapshot = campaignsByProduct;
                if (snapshot == null) {
                    refreshCampaigns();
                    snapshot = campaignsByProduct;
                }
            }
        }
        if (snapshot == null) {
            throw new OfferDependencyException("Offer campaigns are temporarily unavailable");
        }
        return snapshot;
    }

    private boolean isCurrentlyActive(OfferCampaign campaign, Instant now) {
        return (campaign.getStartsAt() == null || !now.isBefore(campaign.getStartsAt()))
                && (campaign.getEndsAt() == null || now.isBefore(campaign.getEndsAt()));
    }

    private boolean isEligible(OfferCampaign campaign, UserEligibility eligibility) {
        String requiredCardType = campaign.getRequiredCardType();
        if (requiredCardType != null && !requiredCardType.isBlank()
                && (eligibility.getCardType() == null
                || !requiredCardType.equalsIgnoreCase(eligibility.getCardType()))) {
            return false;
        }
        BigDecimal minimumAmount = campaign.getMinimumPastPurchasedAmount();
        return minimumAmount == null
                || eligibility.getPastPurchasedAmount().compareTo(minimumAmount) >= 0;
    }
}
