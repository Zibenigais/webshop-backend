package fi.school.webshop.product_service.category;

import fi.school.webshop.product_service.category.dto.CreateCategoryRequest;
import fi.school.webshop.product_service.category.dto.UpdateCategoryRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> findAll() {
        return repository.findAll();
    }

    public Category findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    public Category create(CreateCategoryRequest request) {
        Category category = CategoryMapper.toEntity(request);
        return repository.save(category);
    }

    public Category update(Long id, UpdateCategoryRequest request) {
        Category category = findById(id);
        category.setName(request.name());
        return repository.save(category);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new CategoryNotFoundException(id);
        }
        repository.deleteById(id);
    }
}
