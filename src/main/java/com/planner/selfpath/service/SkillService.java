package com.planner.selfpath.service;

import com.planner.selfpath.model.Skill;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.SkillRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SkillService {

    private final SkillRepository skillRepository;

    public List<Skill> getUserSkills(Long userId) {
        return skillRepository.findByUserId(userId);
    }

    @Transactional
    public Skill create(User user, String name, String description, Integer targetLevel) {
        Skill skill = Skill.builder()
                .user(user)
                .name(name)
                .description(description)
                .currentLevel(1)
                .targetLevel(targetLevel)
                .build();
        return skillRepository.save(skill);
    }

    @Transactional
    public Skill updateLevel(Long skillId, int newLevel) {
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new IllegalArgumentException("Навык не найден"));
        skill.setCurrentLevel(Math.max(1, Math.min(10, newLevel)));
        return skillRepository.save(skill);
    }

    @Transactional
    public void delete(Long id) {
        skillRepository.deleteById(id);
    }
}