package com.planner.selfpath.service;

import com.planner.selfpath.model.Category;
import com.planner.selfpath.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category create(String name, String description, String color, String icon) {
        Category category = Category.builder()
                .name(name)
                .description(description)
                .color(color)
                .icon(icon)
                .build();
        return categoryRepository.save(category);
    }
}