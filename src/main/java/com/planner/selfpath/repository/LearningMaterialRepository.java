package com.planner.selfpath.repository;

import com.planner.selfpath.model.LearningMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface LearningMaterialRepository extends JpaRepository<LearningMaterial, Long> {
    List<LearningMaterial> findByUserId(Long userId);
    List<LearningMaterial> findByUserIdAndStatus(Long userId, String status);
}