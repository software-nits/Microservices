package com.software.orderservice.utils;

import com.software.orderservice.bean.OrderDetails;
import com.software.orderservice.dto.OrderDetailsRequest;
import com.software.orderservice.dto.OrderDetailsResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OdderMapperTest {
    @Test
    void mapsRequestToNewOrderWithUnsetDatabaseId() {
        OrderDetails order = OdderMapper.mapToRequest(new OrderDetailsRequest(19.95, "mouse", 3));

        assertEquals(0, order.getId());
        assertEquals(19.95, order.getPrice());
        assertEquals("mouse", order.getProductName());
        assertEquals(3, order.getQuantity());
    }

    @Test
    void mapsOrderToResponse() {
        OrderDetailsResponse response = OdderMapper.mapToResponse(
                new OrderDetails(9, "keyboard", 2, 45.5));

        assertEquals(new OrderDetailsResponse(9, 45.5, "keyboard", 2), response);
    }
}
