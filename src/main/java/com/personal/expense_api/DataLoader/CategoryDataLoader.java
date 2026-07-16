package com.personal.expense_api.DataLoader;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.personal.expense_api.model.Category;
import com.personal.expense_api.repository.CategoryRepository;

@Component
public class CategoryDataLoader implements CommandLineRunner {

    private final CategoryRepository categoryRepository;

    public CategoryDataLoader(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public void run(String... args) {
        List<String> defaultNames = List.of("Food", "Health", "Travel", "Shopping", "Bills");

        for (String name : defaultNames) {
            categoryRepository.findByName(name).orElseGet(() -> {
                Category category = new Category(name, true);
                return categoryRepository.save(category);
            });
        }
    }
}