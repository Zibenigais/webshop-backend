package fi.school.webshop.product_service.product.dto;

import java.math.BigDecimal;
import java.util.Optional;

public record PatchProductRequest(
    Optional<String> name,
    Optional<String> description,
    Optional<Long> categoryId,
    Optional<BigDecimal> price,
    Optional<Integer> stock
) { }