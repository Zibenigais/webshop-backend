package fi.school.webshop.product_service.product;

import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.graphql.data.method.annotation.SchemaMapping;
import org.springframework.stereotype.Controller;
import java.util.List;

@Controller
public class ProductGraphQlController {

    private final ProductService products;

    public ProductGraphQlController(ProductService products) {
        this.products = products;
    }

    @QueryMapping
    public List<Product> products() {
        return products.findAll();
    }

    // A missing id is a valid "nothing found" answer in GraphQL: data.product is null, not an error.
    @QueryMapping
    public Product product(@Argument Long id) {
        try {
            return products.findById(id);
        } catch (ProductNotFoundException e) {
            return null;
        }
    }

    // The schema keeps category flat (String!), while the entity holds a Category object.
    @SchemaMapping(typeName = "Product")
    public String category(Product product) {
        return product.getCategory().getName();
    }

    // The entity stores a stock count; the schema exposes only whether it is in stock.
    @SchemaMapping(typeName = "Product")
    public boolean inStock(Product product) {
        return product.getStock() > 0;
    }
}
