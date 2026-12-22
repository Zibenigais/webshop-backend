package fi.school.webshop.main_service.order;

public class ProductNotFoundException extends RuntimeException {

    public ProductNotFoundException(Long id) {
        super("No product exists with id " + id);
    }
}
