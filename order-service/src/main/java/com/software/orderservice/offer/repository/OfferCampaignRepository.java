package com.software.orderservice.offer.repository;

import com.software.orderservice.offer.model.OfferCampaign;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OfferCampaignRepository extends JpaRepository<OfferCampaign, Long> {
    List<OfferCampaign> findByActiveTrue();
}
