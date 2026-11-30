package com.planner.selfpath.service;

import com.planner.selfpath.model.JournalEntry;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.JournalEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class JournalService {

    private final JournalEntryRepository journalEntryRepository;

    public List<JournalEntry> getUserEntries(Long userId) {
        return journalEntryRepository.findByUserIdOrderByEntryDateDesc(userId);
    }

    public JournalEntry getByDate(Long userId, LocalDate date) {
        return journalEntryRepository.findByUserIdAndEntryDate(userId, date)
                .orElse(null);
    }

    @Transactional
    public JournalEntry createOrUpdate(User user, LocalDate date, String title, String content, Short moodScore) {
        return journalEntryRepository.findByUserIdAndEntryDate(user.getId(), date)
                .map(existing -> {
                    existing.setTitle(title);
                    existing.setContent(content);
                    existing.setMoodScore(moodScore);
                    return journalEntryRepository.save(existing);
                })
                .orElseGet(() -> {
                    JournalEntry entry = JournalEntry.builder()
                            .user(user)
                            .entryDate(date)
                            .title(title)
                            .content(content)
                            .moodScore(moodScore)
                            .build();
                    return journalEntryRepository.save(entry);
                });
    }

    @Transactional
    public void delete(Long id) {
        journalEntryRepository.deleteById(id);
    }
}