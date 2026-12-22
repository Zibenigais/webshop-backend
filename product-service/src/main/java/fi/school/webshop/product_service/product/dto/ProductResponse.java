package fi.school.webshop.product_service.product.dto;

import fi.school.webshop.product_service.category.dto.CategoryResponse;
import java.math.BigDecimal;

public record ProductResponse(
    Long id,
    String name,
    String sku,
    String description,
    CategoryResponse category,
    BigDecimal price,
    int stock,
    boolean inStock
) { }