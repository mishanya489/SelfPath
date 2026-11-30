package com.planner.selfpath.service;

import com.planner.selfpath.model.User;
import com.planner.selfpath.model.UserSettings;
import com.planner.selfpath.repository.UserRepository;
import com.planner.selfpath.repository.UserSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserSettingsRepository userSettingsRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public User register(String username, String email, String rawPassword, String firstName, String lastName) {
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Пользователь с таким именем уже существует");
        }
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Пользователь с таким email уже существует");
        }

        User user = User.builder()
                .username(username)
                .email(email)
                .passwordHash(passwordEncoder.encode(rawPassword))
                .firstName(firstName)
                .lastName(lastName)
                .enabled(true)
                .build();

        user = userRepository.save(user);

        // Создаём настройки по умолчанию
        UserSettings settings = UserSettings.builder()
                .user(user)
                .theme("LIGHT")
                .language("ru")
                .notificationsEnabled(true)
                .timezone("Europe/Moscow")
                .build();

        userSettingsRepository.save(settings);
        user.setSettings(settings);

        return user;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));
    }
}