package fi.school.webshop.main_service.order.dto;

public record OrderLineResponse(
    Long id,
    Long productId,
    java.math.BigDecimal productPrice,
    int quantity
) { }
