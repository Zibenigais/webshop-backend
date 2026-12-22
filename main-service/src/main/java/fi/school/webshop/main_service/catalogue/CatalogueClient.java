package fi.school.webshop.main_service.catalogue;

import org.springframework.graphql.client.HttpGraphQlClient;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * The Main Service as a client of the Product Service's GraphQL API.
 * It codes against the Product Service's schema, never its Java.
 */
@Service
public class CatalogueClient {

    // Asks for the two fields an order needs and nothing else: the fewer
    // fields we depend on, the more freely the catalogue can change.
    private static final String PRODUCT_FOR_ORDER = """
        query($id: ID!) {
          product(id: $id) {
            price
            inStock
          }
        }
        """;

    private final HttpGraphQlClient client;

    public CatalogueClient(HttpGraphQlClient client) {
        this.client = client;
    }

    /** @return the product's price and stock, or null if the catalogue has no such product. */
    public ProductInfo fetchForOrder(Long productId) {
        try {
            return client.document(PRODUCT_FOR_ORDER)
                    .variable("id", productId)
                    .retrieve("product")
                    .toEntity(ProductInfo.class)
                    .block();   // checkout needs the answer before it can continue
        } catch (RuntimeException e) {
            // A local lookup could only come back empty. A remote one can be refused,
            // time out or answer with errors: fail the checkout rather than guess a price.
            throw new CatalogueUnavailableException(productId, e);
        }
    }

    // Price stays a BigDecimal on this side: it is money, and it is what the order stores.
    public record ProductInfo(BigDecimal price, boolean inStock) {}
}
