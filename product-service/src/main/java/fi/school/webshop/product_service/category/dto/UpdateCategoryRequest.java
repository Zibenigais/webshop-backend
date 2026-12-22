package fi.school.webshop.product_service.category.dto;

import jakarta.validation.constraints.*;

public record UpdateCategoryRequest(
        @NotBlank
        @Size(max = 60)
        String name
) {}
