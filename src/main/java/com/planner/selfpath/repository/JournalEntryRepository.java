package com.planner.selfpath.repository;

import com.planner.selfpath.model.JournalEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface JournalEntryRepository extends JpaRepository<JournalEntry, Long> {
    List<JournalEntry> findByUserIdOrderByEntryDateDesc(Long userId);
    Optional<JournalEntry> findByUserIdAndEntryDate(Long userId, LocalDate entryDate);
}