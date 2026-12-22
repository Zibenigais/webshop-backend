package fi.school.webshop.product_service.category;

import fi.school.webshop.product_service.category.dto.CategoryResponse;
import fi.school.webshop.product_service.category.dto.CreateCategoryRequest;

public class CategoryMapper {

    public static Category toEntity(CreateCategoryRequest request) {
        Category category = new Category();
        category.setName(request.name());
        return category;
    }

    public static CategoryResponse toResponse(Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName()
        );
    }
}
