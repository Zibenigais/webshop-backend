package fi.school.webshop.main_service.catalogue;

public class CatalogueUnavailableException extends RuntimeException {

    public CatalogueUnavailableException(Long productId, Throwable cause) {
        super("The catalogue could not be reached to look up product " + productId, cause);
    }
}
