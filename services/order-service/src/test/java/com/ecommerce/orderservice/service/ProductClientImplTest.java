package com.ecommerce.orderservice.service;

import com.ecommerce.orderservice.client.ProductClient;
import com.ecommerce.orderservice.client.ProductClientImpl;
import com.ecommerce.orderservice.dto.ProductResponse;
import com.ecommerce.orderservice.exception.ProductNotFoundException;
import com.ecommerce.orderservice.exception.ProductServiceException;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.mockwebserver.SocketPolicy;
import org.junit.After;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientRequestException;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class ProductClientImplTest {


    private MockWebServer mockWebServer;
    private ProductClient productClient;

    @BeforeEach
    void setUp() throws IOException {

        mockWebServer = new MockWebServer();
        mockWebServer.start();

        WebClient webClient = WebClient.builder()
                .baseUrl(mockWebServer.url("/").toString())
                .build();

        productClient = new ProductClientImpl(webClient);

    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void getProductShouldReturnWhenResponseIsSuccessful()
            throws InterruptedException {

        UUID productId = UUID.randomUUID();

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(200)
                .setHeader(HttpHeaders.CONTENT_TYPE,
                        MediaType.APPLICATION_JSON_VALUE)
                .setBody("""
                        
                         {
                                                    "id": "%s",
                                                    "sku": "TEST-SKU",
                                                    "name": "Test Product",
                                                    "description": "Product for testing",
                                                    "price": 50.00,
                                                    "quantity": 10,
                                                    "status": "ACTIVE",
                                                    "categoryId": null,
                                                    "categoryName": "Electronics",
                                                    "createdAt": "2026-01-01T10:00:00Z",
                                                    "updatedAt": "2026-01-01T10:00:00Z"
                                                }
                        
                        """.formatted(productId)));

        ProductResponse response = productClient.getProduct(productId);

        assertNotNull(response);
        assertEquals(productId,response.id());
        assertEquals("TEST-SKU",response.sku());
        assertEquals("Test Product",response.name());
        assertEquals("ACTIVE", response.status());
        assertEquals(50.00, response.price().doubleValue());

        RecordedRequest recordedRequest =
                mockWebServer.takeRequest(1, TimeUnit.SECONDS);

        assertNotNull(recordedRequest);
        assertEquals("GET", recordedRequest.getMethod());
        assertEquals("/api/products/" + productId,
                recordedRequest.getPath());

    }

    @Test
    void getProductShouldThrowProductNotFoundWhenResponseIs404() {

        UUID productID = UUID.randomUUID();

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(404)
                .setBody("Product not found"));

        assertThrows(
                ProductNotFoundException.class,
                () -> productClient.getProduct(productID)
        );
    }


    @Test
    void getProductShouldThrowProductServiceExceptionWhenResponseIs400() {

        UUID productId = UUID.randomUUID();

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(400)
                .setBody("Bad Request"));

        assertThrows(
                ProductServiceException.class,
                () -> productClient.getProduct(productId)
        );
    }

    @Test
    void getProductShouldThrowProductServiceExceptionWhenResponseIs500() {

        UUID productId = UUID.randomUUID();

        mockWebServer.enqueue(new MockResponse()
                .setResponseCode(500)
                .setBody("Internal server error"));

        assertThrows(
                ProductServiceException.class,
                () -> productClient.getProduct(productId)
        );
    }

    @Test
    void getProductShouldThrowRequestExceptionWhenConnectionFails() {

        UUID productId = UUID.randomUUID();

        mockWebServer.enqueue(new MockResponse()
                .setSocketPolicy(SocketPolicy.DISCONNECT_AT_START));

        assertThrows(
                WebClientRequestException.class,
                () -> productClient.getProduct(productId)
        );
    }

 }
