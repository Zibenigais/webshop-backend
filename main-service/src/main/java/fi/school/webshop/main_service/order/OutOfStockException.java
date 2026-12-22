package fi.school.webshop.main_service.order;

public class OutOfStockException extends RuntimeException {

    public OutOfStockException(Long productId) {
        super("Product " + productId + " is out of stock");
    }
}
