package com.planner.selfpath.repository;

import com.planner.selfpath.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}