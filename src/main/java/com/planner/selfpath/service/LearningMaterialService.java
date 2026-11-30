package com.planner.selfpath.service;

import com.planner.selfpath.model.LearningMaterial;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.LearningMaterialRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LearningMaterialService {

    private final LearningMaterialRepository learningMaterialRepository;

    public List<LearningMaterial> getUserMaterials(Long userId) {
        return learningMaterialRepository.findByUserId(userId);
    }

    public List<LearningMaterial> getByStatus(Long userId, String status) {
        return learningMaterialRepository.findByUserIdAndStatus(userId, status);
    }

    @Transactional
    public LearningMaterial create(User user, String title, String type, String url) {
        LearningMaterial material = LearningMaterial.builder()
                .user(user)
                .title(title)
                .type(type)
                .url(url)
                .status("PLANNED")
                .progress(0)
                .build();
        return learningMaterialRepository.save(material);
    }

    @Transactional
    public LearningMaterial updateStatus(Long id, String status, Integer progress) {
        LearningMaterial material = learningMaterialRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Материал не найден"));
        material.setStatus(status);
        if (progress != null) {
            material.setProgress(Math.max(0, Math.min(100, progress)));
        }
        if ("COMPLETED".equals(status)) {
            material.setProgress(100);
        }
        return learningMaterialRepository.save(material);
    }

    @Transactional
    public void delete(Long id) {
        learningMaterialRepository.deleteById(id);
    }
}