package fi.school.webshop.product_service.product;

import fi.school.webshop.product_service.product.dto.CreateProductRequest;
import fi.school.webshop.product_service.product.dto.PatchProductRequest;
import fi.school.webshop.product_service.product.dto.ProductResponse;
import fi.school.webshop.product_service.product.dto.UpdateProductRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        return service.findAll().stream()
            .map(ProductMapper::toResponse)
            .toList();
    }

    @GetMapping("/{id}")
    public ProductResponse getById(@PathVariable Long id) {
        return ProductMapper.toResponse(service.findById(id));
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest request) {
        Product saved = service.create(request);
        return ResponseEntity
            .created(URI.create("/api/v1/products/" + saved.getId()))
            .body(ProductMapper.toResponse(saved));
    }

    @PutMapping("/{id}")
    public ProductResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        return ProductMapper.toResponse(service.update(id, request));
    }

    @PatchMapping("/{id}")
    public ProductResponse patch(
            @PathVariable Long id,
            @RequestBody PatchProductRequest request) {
        return ProductMapper.toResponse(service.patch(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}