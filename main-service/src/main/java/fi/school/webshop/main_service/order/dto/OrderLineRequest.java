package fi.school.webshop.main_service.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderLineRequest(
    @NotNull Long productId,
    @Min(1) int quantity
) { }