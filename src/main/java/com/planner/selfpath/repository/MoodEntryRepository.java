package com.planner.selfpath.repository;

import com.planner.selfpath.model.MoodEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MoodEntryRepository extends JpaRepository<MoodEntry, Long> {
    List<MoodEntry> findByUserIdAndEntryDateBetween(Long userId, LocalDate from, LocalDate to);
    Optional<MoodEntry> findByUserIdAndEntryDate(Long userId, LocalDate entryDate);
}