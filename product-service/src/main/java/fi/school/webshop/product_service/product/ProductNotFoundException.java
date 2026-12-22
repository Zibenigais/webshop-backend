package fi.school.webshop.product_service.product;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("No product exists with id " + id);
    }
}
