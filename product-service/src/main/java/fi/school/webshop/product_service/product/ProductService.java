package fi.school.webshop.product_service.product;

import fi.school.webshop.product_service.category.Category;
import fi.school.webshop.product_service.category.CategoryNotFoundException;
import fi.school.webshop.product_service.category.CategoryRepository;
import fi.school.webshop.product_service.product.dto.CreateProductRequest;
import fi.school.webshop.product_service.product.dto.PatchProductRequest;
import fi.school.webshop.product_service.product.dto.UpdateProductRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional
public class ProductService {

    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products,
                          CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    // Known N+1: this loads the products in one query, then ProductMapper.toResponse
    // calls product.getCategory() on each one, and every lazy category fires its own
    // select. The fix is a fetch join, but a fetch join interacts with pagination, so
    // it is deferred until pagination is covered. Left visible on purpose.
    public List<Product> findAll() {
        return products.findAll();
    }

    public Product findById(Long id) {
        return products.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
    }

    public Product create(CreateProductRequest request) {
        if (products.existsBySku(request.sku())) {
            throw new DuplicateSkuException(request.sku());
        }
        Category category = resolveCategory(request.categoryId());
        return products.save(ProductMapper.toEntity(request, category));
    }

    public Product update(Long id, UpdateProductRequest request) {
        Product product = findById(id);
        product.setName(request.name());
        product.setDescription(request.description());
        product.setCategory(resolveCategory(request.categoryId()));
        product.setPrice(request.price());
        product.setStock(request.stock());
        return products.save(product);
    }

    public Product patch(Long id, PatchProductRequest request) {
        Product product = findById(id);
        request.name()       .ifPresent(product::setName);
        request.description().ifPresent(product::setDescription);
        request.categoryId() .ifPresent(cid -> product.setCategory(
                                             resolveCategory(cid)));
        request.price()      .ifPresent(product::setPrice);
        request.stock()      .ifPresent(product::setStock);
        return products.save(product);
    }

    public void delete(Long id) {
        if (!products.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        // Order lines live in the Main Service's database now, so there is no
        // foreign key left to stop this delete. Keeping the two consistent
        // across services is not solved yet.
        products.deleteById(id);
    }

    private Category resolveCategory(Long categoryId) {
        return categories.findById(categoryId)
            .orElseThrow(() -> new CategoryNotFoundException(categoryId));
    }
}
