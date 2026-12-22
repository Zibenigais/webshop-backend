package fi.school.webshop.product_service.category;

public class CategoryNotFoundException extends RuntimeException {

    public CategoryNotFoundException(Long id) {
        super("No category exists with id " + id);
    }
}
