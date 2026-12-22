package fi.school.webshop.main_service.order;

import fi.school.webshop.main_service.ApiIntegrationTest;
import fi.school.webshop.main_service.catalogue.CatalogueClient;
import fi.school.webshop.main_service.catalogue.CatalogueClient.ProductInfo;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class OrderEndpointTest extends ApiIntegrationTest {

    @Autowired OrderRepository orderRepository;

    // The Product Service is another program now: these tests stand in for it.
    @MockitoBean CatalogueClient catalogueClient;

    private final Long productId1 = 1L;
    private final Long productId2 = 2L;
    private String customerToken;
    private String otherCustomerToken;

    @BeforeAll
    void registerCustomers() throws Exception {
        orderRepository.deleteAll();

        // Register two customers — they exist for the whole test class
        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "testcustomer",
                    "password", "password123"))))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "othercustomer",
                    "password", "password123"))))
            .andExpect(status().isCreated());
    }

    @BeforeEach
    void resetOrdersAndRefreshTokens() throws Exception {
        // Wipe orders before each test
        orderRepository.deleteAll();

        // What the catalogue answers. Anything not listed is unknown (null).
        when(catalogueClient.fetchForOrder(productId1))
            .thenReturn(new ProductInfo(new BigDecimal("19.99"), true));
        when(catalogueClient.fetchForOrder(productId2))
            .thenReturn(new ProductInfo(new BigDecimal("12.50"), true));

        // Refresh tokens — JWT is stateless so login always works
        String r1 = mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "testcustomer",
                    "password", "password123"))))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        customerToken = extractToken(r1);

        String r2 = mvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "username", "othercustomer",
                    "password", "password123"))))
            .andExpect(status().isOk())
            .andReturn().getResponse().getContentAsString();
        otherCustomerToken = extractToken(r2);
    }

    @Test
    void placingAnOrderWithTwoLinesReturnsBothLines() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(
                        Map.of("productId", productId1, "quantity", 3),
                        Map.of("productId", productId2, "quantity", 1)
                    )
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.lines.length()").value(2))
            .andExpect(jsonPath("$.lines[0].productId").value(productId1))
            .andExpect(jsonPath("$.lines[0].quantity").value(3))
            .andExpect(jsonPath("$.lines[1].productId").value(productId2))
            .andExpect(jsonPath("$.lines[1].quantity").value(1));
    }


    @Test
    void placingAnOrderWithANonExistentProductReturns404() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(
                        Map.of("productId", 9999L, "quantity", 1)
                    )
                ))))
            .andExpect(status().isNotFound());
    }



    @Test
    void aCustomerCanFetchTheirOwnOrder() throws Exception {
        String createResponse = mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(
                        Map.of("productId", productId1, "quantity", 1)
                    )
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        Long orderId = json.readTree(createResponse).get("id").asLong();

        mvc.perform(get("/api/v1/orders/" + orderId)
                .header("Authorization", customerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(orderId))
            .andExpect(jsonPath("$.username").value("testcustomer"));
    }

    @Test
    void aCustomerCannotSeeAnotherCustomersOrder() throws Exception {
        // testcustomer places an order
        String createResponse = mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(
                        Map.of("productId", productId1, "quantity", 1)
                    )
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        Long orderId = json.readTree(createResponse).get("id").asLong();

        // othercustomer tries to fetch it — gets 404, not 403
        mvc.perform(get("/api/v1/orders/" + orderId)
                .header("Authorization", otherCustomerToken))
            .andExpect(status().isNotFound());
    }

    @Test
    void aCustomerOnlySeesTheirOwnOrdersInTheList() throws Exception {
        // testcustomer places two orders
        mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(Map.of("productId", productId1, "quantity", 1))
                ))))
            .andExpect(status().isCreated());

        mvc.perform(post("/api/v1/orders")
                .header("Authorization", customerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(Map.of("productId", productId2, "quantity", 2))
                ))))
            .andExpect(status().isCreated());

        // testcustomer sees both
        mvc.perform(get("/api/v1/orders")
                .header("Authorization", customerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2));

        // othercustomer sees none
        mvc.perform(get("/api/v1/orders")
                .header("Authorization", otherCustomerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void filteringByAnUnknownStatusReturns400() throws Exception {
        mvc.perform(get("/api/v1/orders")
                .param("status", "BANANA")
                .header("Authorization", customerToken))
            .andExpect(status().isBadRequest());
    }

    @Test
    void filteringByStatusLeavesOutOrdersWithOtherStatuses() throws Exception {
        // The API can only create PENDING orders, so the PAID one is saved
        // directly — otherwise there would be nothing for the filter to remove
        Order paid = new Order("testcustomer");
        paid.setStatus(OrderStatus.PAID);
        orderRepository.save(paid);

        Long pendingId = placeOrder(customerToken, productId1);

        mvc.perform(get("/api/v1/orders")
                .param("status", "PENDING")
                .header("Authorization", customerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(pendingId))
            .andExpect(jsonPath("$[0].status").value("PENDING"));
    }

    @Test
    void filteringBySinceLeavesOutOlderOrders() throws Exception {
        placeOrder(customerToken, productId1);
        Instant between = Instant.now();
        Long newerId = placeOrder(customerToken, productId2);

        mvc.perform(get("/api/v1/orders")
                .param("since", between.toString())
                .header("Authorization", customerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].id").value(newerId));
    }

    @Test
    void unauthenticatedOrderRequestReturns401() throws Exception {
        mvc.perform(post("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnauthorized());
    }

    private Long placeOrder(String token, Long productId) throws Exception {
        String response = mvc.perform(post("/api/v1/orders")
                .header("Authorization", token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "lines", List.of(Map.of("productId", productId, "quantity", 1))
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();
        return json.readTree(response).get("id").asLong();
    }
}
