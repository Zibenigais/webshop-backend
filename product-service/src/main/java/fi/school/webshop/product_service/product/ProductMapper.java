package fi.school.webshop.product_service.product;

import fi.school.webshop.product_service.category.Category;
import fi.school.webshop.product_service.category.CategoryMapper;
import fi.school.webshop.product_service.product.dto.CreateProductRequest;
import fi.school.webshop.product_service.product.dto.ProductResponse;

public class ProductMapper {

    public static Product toEntity(CreateProductRequest request,
                                   Category category) {
        return new Product(
            request.name(),
            request.sku(),
            request.description(),
            category,
            request.price(),
            request.stock()
        );
    }

    public static ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getName(),
            product.getSku(),
            product.getDescription(),
            CategoryMapper.toResponse(product.getCategory()),
            product.getPrice(),
            product.getStock(),
            product.getStock() > 0
        );
    }
}