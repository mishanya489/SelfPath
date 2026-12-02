package com.planner.selfpath.controller;

import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.service.HabitCompletionService;
import com.planner.selfpath.service.HabitService;
import com.planner.selfpath.service.ViewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class HabitController {

    private final CurrentUser currentUser;
    private final ViewService viewService;
    private final HabitService habitService;
    private final HabitCompletionService completionService;

    @GetMapping("/habits")
    public String habits(Authentication authentication, Model model) {
        Long userId = currentUser.get(authentication).getId();
        model.addAttribute("title", "Привычки — SelfPath");
        model.addAttribute("habits", viewService.habits(userId));
        model.addAttribute("logs", viewService.habitLogs(userId, LocalDate.now().minusDays(30), LocalDate.now()));
        model.addAttribute("categories", viewService.categories());
        model.addAttribute("habitRequest", new Requests.HabitCreateRequest(null, null, null, "DAILY"));
        return "habits";
    }

    @PostMapping("/habits")
    public String create(Authentication authentication,
                         @Valid @ModelAttribute("habitRequest") Requests.HabitCreateRequest request,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            Long userId = currentUser.get(authentication).getId();
            model.addAttribute("title", "Привычки — SelfPath");
            model.addAttribute("habits", viewService.habits(userId));
            model.addAttribute("logs", viewService.habitLogs(userId, LocalDate.now().minusDays(30), LocalDate.now()));
            model.addAttribute("categories", viewService.categories());
            return "habits";
        }
        habitService.createHabit(currentUser.get(authentication), request.title(), request.description(),
                request.categoryName(), request.frequency());
        return "redirect:/habits";
    }

    @PostMapping("/habits/{id}/complete")
    public String complete(Authentication authentication,
                           @PathVariable Long id,
                           @RequestParam(required = false) String note) {
        completionService.complete(id, currentUser.get(authentication).getId(),
                LocalDate.now(), note);
        return "redirect:/habits?done";
    }
}
