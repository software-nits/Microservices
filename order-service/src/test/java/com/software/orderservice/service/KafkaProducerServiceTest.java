package com.software.orderservice.service;

import com.software.orderservice.bean.OrderDetails;
import com.software.orderservice.dto.OrderEvent;
import com.software.orderservice.orderclien.ProducerClient;
import com.software.orderservice.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class KafkaProducerServiceTest {
    @Mock
    private ProducerClient producerClient;
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private WebClient webClient;

    private KafkaProducerService service;

    @BeforeEach
    void setUp() {
        service = new KafkaProducerService(producerClient, orderRepository, webClient);
    }

    @Test
    void productDetailsSendsFoundOrderAsEventAndReturnsProductName() {
        when(orderRepository.findByproductName("phone"))
                .thenReturn(Optional.of(new OrderDetails(4, "phone", 2, 99.0)));
        when(producerClient.produceOrderEvent(any(OrderEvent.class))).thenReturn("published");

        assertEquals("phone", service.productDetails("phone"));

        ArgumentCaptor<OrderEvent> eventCaptor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(producerClient).produceOrderEvent(eventCaptor.capture());
        assertEquals("phone", eventCaptor.getValue().getProductName());
        assertEquals(2, eventCaptor.getValue().getQuantity());
        assertEquals(99.0, eventCaptor.getValue().getPrice());
    }

    @Test
    void productDetailsSendsEmptyEventWhenOrderIsMissing() {
        when(orderRepository.findByproductName("missing")).thenReturn(Optional.empty());
        when(producerClient.produceOrderEvent(any(OrderEvent.class))).thenReturn("published");

        assertEquals("missing", service.productDetails("missing"));

        ArgumentCaptor<OrderEvent> eventCaptor = ArgumentCaptor.forClass(OrderEvent.class);
        verify(producerClient).produceOrderEvent(eventCaptor.capture());
        assertEquals(null, eventCaptor.getValue().getProductName());
        assertEquals(null, eventCaptor.getValue().getQuantity());
        assertEquals(null, eventCaptor.getValue().getPrice());
    }

    @Test
    void fallbackReturnsFallbackProductName() {
        assertEquals("i-phone1", service.producerServiceFallBackMethod(
                "phone", new RuntimeException("producer unavailable")));
    }
}
