package com.ecommerce.orderservice.controller;


import com.ecommerce.orderservice.dto.CreateOrderRequest;
import com.ecommerce.orderservice.dto.OrderResponse;
import com.ecommerce.orderservice.entity.OrderStatus;
import com.ecommerce.orderservice.service.OrderService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(OrderController.class)
@AutoConfigureMockMvc(addFilters = false)
public class OrderControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderService orderService;

    @Test
    void createOrderShouldReturn200WhenOrderIsCreated() throws Exception {

        UUID userId = UUID.randomUUID();
        UUID orderId = UUID.randomUUID();

        OrderResponse response = new OrderResponse(
                orderId,
                userId,
                OrderStatus.PENDING,
                new BigDecimal("100.00"),
                List.of(),
                Instant.parse("2026-01-01T10:00:00Z"),
                Instant.parse("2026-01-01T10:00:00Z")
        );

        when(orderService.createOrder(
                org.mockito.ArgumentMatchers.eq(userId),
                org.mockito.ArgumentMatchers.any(CreateOrderRequest.class)
        )).thenReturn(response);

        mockMvc.perform(post("/api/orders")
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [
                                        {
                                            "productId": "%s",
                                            "quantity": 2
                                        }
                                    ]
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(orderId.toString()))
                .andExpect(jsonPath("$.userId").value(userId.toString()))
                .andExpect(jsonPath("$.status").value("PENDING"))
                .andExpect(jsonPath("$.totalAmount").value(100.00))
                .andExpect(jsonPath("$.items").isArray());

    }

    @Test
    void createOrderShouldReturn400WhenItemsAreEmpty() throws Exception {

        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/orders")
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(
                                """
                                        {
                                        "items": []
                                        }
                                        """
                        ))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("items: Order must contain at least one item"));

        verifyNoInteractions(orderService);

    }

    @Test
    void createOrderShouldReturn400WhenQuantityIsZero() throws Exception {

        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/orders")
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                "items": [
                                {
                                        "productId": "%s",
                                        "quantity": 0
                                
                                }]
                                }
                                """.formatted(UUID.randomUUID())))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("items[0].quantity: Quantity must be at least 1"));
        verifyNoInteractions(orderService);
    }

    @Test
    void createOrderShouldReturn400WhenProductIdIsMissing() throws Exception {

        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/orders")
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "items": [
                                        {
                                            "quantity": 2}
                                
                                    ]
                                }
                                
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("items[0].productId: Product ID is required"));
        verifyNoInteractions(orderService);


    }

    @Test
    void createOrderShouldReturn400WhenQuantityIsMissing() throws Exception {

        UUID userId = UUID.randomUUID();

        mockMvc.perform(post("/api/orders")
                        .param("userId", userId.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                  {
                                  "items": [
                                  {
                                  "productId": "%s"     
                                  }]
                                  }
                                """.formatted(UUID.randomUUID())))
                .andDo(result -> {
                    Exception exception = result.getResolvedException();

                    if (exception != null) {
                        exception.printStackTrace();
                    }
                })
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message")
                        .value("items[0].quantity: Quantity is required"));
        verifyNoInteractions(orderService);

    }
}
