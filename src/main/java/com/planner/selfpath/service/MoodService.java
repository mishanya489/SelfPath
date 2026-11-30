package com.planner.selfpath.service;

import com.planner.selfpath.model.MoodEntry;
import com.planner.selfpath.model.User;
import com.planner.selfpath.repository.MoodEntryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MoodService {

    private final MoodEntryRepository moodEntryRepository;

    public List<MoodEntry> getForPeriod(Long userId, LocalDate from, LocalDate to) {
        return moodEntryRepository.findByUserIdAndEntryDateBetween(userId, from, to);
    }

    public MoodEntry getByDate(Long userId, LocalDate date) {
        return moodEntryRepository.findByUserIdAndEntryDate(userId, date)
                .orElse(null);
    }

    @Transactional
    public MoodEntry save(User user, LocalDate date, Short moodScore, Short energyScore, String note) {
        return moodEntryRepository.findByUserIdAndEntryDate(user.getId(), date)
                .map(existing -> {
                    existing.setMoodScore(moodScore);
                    existing.setEnergyScore(energyScore);
                    existing.setNote(note);
                    return moodEntryRepository.save(existing);
                })
                .orElseGet(() -> {
                    MoodEntry entry = MoodEntry.builder()
                            .user(user)
                            .entryDate(date)
                            .moodScore(moodScore)
                            .energyScore(energyScore)
                            .note(note)
                            .build();
                    return moodEntryRepository.save(entry);
                });
    }
}