package fi.school.webshop.product_service.product;

import fi.school.webshop.product_service.ApiIntegrationTest;
import fi.school.webshop.product_service.category.Category;
import fi.school.webshop.product_service.category.CategoryRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import java.math.BigDecimal;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class ProductEndpointTest extends ApiIntegrationTest {

    @Autowired ProductRepository productRepository;
    @Autowired CategoryRepository categoryRepository;

    private Long categoryId;
    private String adminToken;

    @BeforeAll
    void seedReferenceData() throws Exception {
        // Delete children before parents: products point at categories
        productRepository.deleteAll();

        // Categories are reference data — seed once for the whole class
        categoryRepository.deleteAll();
        Category mythical = categoryRepository.save(new Category("Mythical foodstuffs"));
        categoryId = mythical.getId();
    }

    @BeforeEach
    void resetProducts() {
        // Wipe mutable data before each test so tests don't affect each other
        productRepository.deleteAll();

        // Login lives in the Main Service, so mint the admin token it would issue
        adminToken = tokenFor("admin", "ADMIN");
    }

    @Test
    void creatingAProductReturnsItWithNestedCategory() throws Exception {
        mvc.perform(post("/api/v1/products")
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",        "Canned unicorn meat",
                    "sku",         "UNI-001",
                    "description", "Limited stock. Very limited.",
                    "categoryId",  categoryId,
                    "price",       "19.99",
                    "stock",       12
                ))))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.name").value("Canned unicorn meat"))
            .andExpect(jsonPath("$.category.name").value("Mythical foodstuffs"))
            .andExpect(jsonPath("$.category.id").value(categoryId));
    }

    @Test
    void creatingAProductWithANonExistentCategoryReturns404() throws Exception {
        mvc.perform(post("/api/v1/products")
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "Ghost product",
                    "sku",        "GHO-001",
                    "description","Points nowhere",
                    "categoryId", 9999L,
                    "price",      "1.00",
                    "stock",      0
                ))))
            .andExpect(status().isNotFound());
    }

    @Test
    void fetchingAllProductsReturnsAllSeededProducts() throws Exception {
        // Seed two products directly via the repository — no HTTP round trip needed
        productRepository.save(new Product(
            "Canned unicorn meat", "UNI-001", "Rare",
            categoryRepository.findById(categoryId).orElseThrow(),
            BigDecimal.valueOf(19.99), 12));
        productRepository.save(new Product(
            "Bottled silence", "SIL-001", "Very quiet",
            categoryRepository.findById(categoryId).orElseThrow(),
            BigDecimal.valueOf(12.50), 5));

        mvc.perform(get("/api/v1/products"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].category.name").value("Mythical foodstuffs"));
    }

    @Test
    void fetchingAProductByIdThatDoesNotExistReturns404() throws Exception {
        mvc.perform(get("/api/v1/products/9999"))
            .andExpect(status().isNotFound());
    }

    @Test
    void patchingOnlyStockLeavesOtherFieldsUnchanged() throws Exception {
        // Create a product first
        String createResponse = mvc.perform(post("/api/v1/products")
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of(
                    "name",       "Lucky socks",
                    "sku",        "SOC-001",
                    "description","Guaranteed lucky",
                    "categoryId", categoryId,
                    "price",      "9.99",
                    "stock",      10
                ))))
            .andExpect(status().isCreated())
            .andReturn().getResponse().getContentAsString();

        Long productId = json.readTree(createResponse).get("id").asLong();

        // Patch only stock — send nothing else
        mvc.perform(patch("/api/v1/products/" + productId)
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(toJson(Map.of("stock", 99))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.stock").value(99))
            .andExpect(jsonPath("$.name").value("Lucky socks"))
            .andExpect(jsonPath("$.price").value(9.99));
    }

    @Test
    void unauthenticatedWriteReturns401() throws Exception {
        mvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isUnauthorized());
    }
}
