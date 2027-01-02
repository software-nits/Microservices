package com.software.orderservice.service;

import com.software.orderservice.bean.OrderDetails;
import com.software.orderservice.dto.OrderDetailsRequest;
import com.software.orderservice.dto.OrderDetailsResponse;
import com.software.orderservice.dto.OrderResponse;
import com.software.orderservice.dto.ProductDetails;
import com.software.orderservice.exception.OrderNotFoundException;
import com.software.orderservice.orderclien.ProductFeignClient;
import com.software.orderservice.repository.OrderRepository;
import com.software.orderservice.retry.constants.RetryStrategyType;
import com.software.orderservice.retry.execuror.RetryExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.retry.support.RetryTemplate;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;
    @Mock
    private RestTemplate restTemplate;
    @Mock
    private ProductFeignClient productFeignClient;
    @Mock
    private RetryExecutor retryExecutor;

    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepository, restTemplate, productFeignClient, retryExecutor);
    }

    @Test
    void saveMapsRequestAndSavedEntityToResponse() {
        when(orderRepository.save(any(OrderDetails.class)))
                .thenReturn(new OrderDetails(17, "keyboard", 2, 49.99));

        OrderDetailsResponse response = orderService.save(new OrderDetailsRequest(49.99, "keyboard", 2));

        assertEquals(new OrderDetailsResponse(17, 49.99, "keyboard", 2), response);
        verify(orderRepository).save(argThat(order ->
                order.getId() == 0 && order.getPrice() == 49.99
                        && order.getQuantity() == 2 && order.getProductName().equals("keyboard")));
    }

    @Test
    void getAllUserMapsEveryStoredOrder() {
        when(orderRepository.findAll()).thenReturn(List.of(
                new OrderDetails(1, "mouse", 1, 10.0),
                new OrderDetails(2, "keyboard", 2, 20.0)));

        assertEquals(List.of(
                new OrderDetailsResponse(1, 10.0, "mouse", 1),
                new OrderDetailsResponse(2, 20.0, "keyboard", 2)), orderService.getAllUser());
    }

    @Test
    void getOrderDetailsByIdCombinesOrderAndProductDetails() {
        OrderDetails order = new OrderDetails(1, "keyboard", 3, 10.0);
        ProductDetails product = product("p-1", "keyboard", "mechanical keyboard", "49.99");
        when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
        when(restTemplate.getForObject(
                "http://product-service/api/product/by-name/keyboard", ProductDetails.class))
                .thenReturn(product);

        OrderResponse response = new RetryTemplate().execute(context -> orderService.getOrderDetailsById(1L));

        assertOrderResponse(response, "p-1", "keyboard", "mechanical keyboard", "49.99", 3);
    }

    @Test
    void getOrderDetailsByIdThrowsWhenOrderDoesNotExist() {
        when(orderRepository.findById(7L)).thenReturn(Optional.empty());

        assertThrows(OrderNotFoundException.class,
                () -> new RetryTemplate().execute(context -> orderService.getOrderDetailsById(7L)));
        verifyNoInteractions(restTemplate);
    }

    @Test
    void customRetryOverloadDelegatesToRetryExecutor() {
        OrderResponse expected = new OrderResponse();
        when(retryExecutor.executeRetry(any(), eq(RetryStrategyType.FIXED_DELAY))).thenReturn(expected);

        assertSame(expected, orderService.getOrderDetailsById(1L, RetryStrategyType.FIXED_DELAY));

        verify(retryExecutor).executeRetry(any(), eq(RetryStrategyType.FIXED_DELAY));
    }

    @Test
    void placedOrderUsesStoredOrderAndProductService() {
        OrderDetails order = new OrderDetails(1, "keyboard", 1, 10.0);
        ProductDetails product = product("p-1", "keyboard", "mechanical keyboard", "49.99");
        when(orderRepository.findByproductName("keyboard")).thenReturn(Optional.of(order));
        when(productFeignClient.getProductByName("keyboard")).thenReturn(product);

        OrderResponse response = orderService.placedOrder("keyboard", 4);

        assertOrderResponse(response, "p-1", "keyboard", "mechanical keyboard", "49.99", 4);
        verify(productFeignClient).getProductByName("keyboard");
    }

    @Test
    void getByIdFallbackReturnsDefaultProduct() {
        OrderResponse response = orderService.getProductFallBackMethod(3L, new RuntimeException("offline"));

        assertEquals("default", response.getProductName());
        assertEquals(0, response.getQuantity());
    }

    @Test
    void placedOrderFallbackReturnsDefaultProduct() {
        OrderResponse response = orderService.getProductFallBackForPlacedOrder(
                "keyboard", 4, new RuntimeException("offline"));

        assertEquals("default", response.getProductName());
        assertEquals(0, response.getQuantity());
    }

    @Test
    void recoverReturnsEmptyProductAndOrderResponse() {
        OrderResponse response = orderService.recover(new OrderNotFoundException("missing"), 3L);

        assertNull(response.getProductId());
        assertNull(response.getProductName());
        assertEquals(0, response.getQuantity());
    }

    private ProductDetails product(String id, String name, String description, String price) {
        ProductDetails product = new ProductDetails();
        product.setId(id);
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        return product;
    }

    private void assertOrderResponse(OrderResponse response, String id, String name,
                                     String description, String price, int quantity) {
        assertEquals(id, response.getProductId());
        assertEquals(name, response.getProductName());
        assertEquals(description, response.getDescription());
        assertEquals(new BigDecimal(price), response.getPrice());
        assertEquals(quantity, response.getQuantity());
    }
}
