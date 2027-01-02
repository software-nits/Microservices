package com.software.orderservice.controller;

import com.software.orderservice.dto.OrderDetailsRequest;
import com.software.orderservice.dto.OrderDetailsResponse;
import com.software.orderservice.dto.OrderResponse;
import com.software.orderservice.dto.PurchaseProduct;
import com.software.orderservice.service.KafkaProducerService;
import com.software.orderservice.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrderControllerTest {
    @Mock
    private OrderService orderService;
    @Mock
    private KafkaProducerService kafkaProducerService;

    private OrderController controller;

    @BeforeEach
    void setUp() {
        controller = new OrderController(orderService, kafkaProducerService);
    }

    @Test
    void createDelegatesOrderAndReturnsCreatedResponse() throws NoSuchMethodException {
        OrderDetailsRequest request = new OrderDetailsRequest(12.5, "mouse", 1);
        OrderDetailsResponse expected = new OrderDetailsResponse(1, 12.5, "mouse", 1);
        when(orderService.save(request)).thenReturn(expected);

        assertEquals(expected, controller.create(request));
        assertEquals(HttpStatus.CREATED, OrderController.class.getMethod("create", OrderDetailsRequest.class)
                .getAnnotation(ResponseStatus.class).value());
    }

    @Test
    void getAllReturnsServiceOrders() {
        List<OrderDetailsResponse> expected = List.of(new OrderDetailsResponse(1, 12.5, "mouse", 1));
        when(orderService.getAllUser()).thenReturn(expected);

        assertEquals(ResponseEntity.ok(expected), controller.getAllOrder());
    }

    @Test
    void getOrderByIdReturnsServiceResponse() {
        OrderResponse expected = new OrderResponse();
        when(orderService.getOrderDetailsById(3L)).thenReturn(expected);

        assertEquals(ResponseEntity.ok(expected), controller.getOrderById(3L));
    }

    @Test
    void placedOrderPassesProductAndQuantityToService() {
        OrderResponse expected = new OrderResponse();
        when(orderService.placedOrder("mouse", 2)).thenReturn(expected);

        assertEquals(ResponseEntity.ok(expected), controller.placedOrder("mouse", 2));
    }

    @Test
    void purchaseProductDelegatesProductList() {
        List<PurchaseProduct> request = List.of(new PurchaseProduct("p-1", 2));
        OrderDetailsResponse expected = new OrderDetailsResponse(1, 12.5, "mouse", 2);
        when(orderService.purchaseProduct(request)).thenReturn(expected);

        assertEquals(ResponseEntity.ok(expected), controller.purchaseProduct(request));
    }

    @Test
    void getProductDetailsDelegatesToProducer() {
        when(kafkaProducerService.productDetails("mouse")).thenReturn("mouse");

        assertEquals("mouse", controller.getProductDetails("mouse"));
        verify(kafkaProducerService).productDetails("mouse");
    }

    @Test
    void validateReturnsValid() {
        assertEquals("valid", controller.validate("Bearer token"));
    }
}
