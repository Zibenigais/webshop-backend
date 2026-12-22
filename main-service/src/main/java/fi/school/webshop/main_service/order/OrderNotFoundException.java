package fi.school.webshop.main_service.order;

public class OrderNotFoundException extends RuntimeException {

    public OrderNotFoundException(Long id) {
        super("No order exists with id " + id);
    }
}
