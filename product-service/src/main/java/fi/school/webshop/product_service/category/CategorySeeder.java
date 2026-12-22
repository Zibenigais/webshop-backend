package fi.school.webshop.product_service.category;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
public class CategorySeeder implements CommandLineRunner {

    private final CategoryRepository categories;

    public CategorySeeder(CategoryRepository categories) {
        this.categories = categories;
    }

    @Override
    public void run(String... args) {
        List<String> names = List.of(
            "Mythical foodstuffs",
            "Questionable apparel",
            "Intangible goods",
            "Vintage liquids"
        );
        for (String name : names) {
            if (!categories.existsByName(name)) {
                categories.save(new Category(name));
            }
        }
    }
}