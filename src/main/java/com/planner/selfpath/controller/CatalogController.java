package com.planner.selfpath.controller;

import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.service.LearningMaterialService;
import com.planner.selfpath.service.MoodService;
import com.planner.selfpath.service.ReminderService;
import com.planner.selfpath.service.SkillService;
import com.planner.selfpath.service.ViewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequiredArgsConstructor
public class CatalogController {

    private final CurrentUser currentUser;
    private final ViewService viewService;
    private final SkillService skillService;
    private final LearningMaterialService materialService;
    private final MoodService moodService;
    private final ReminderService reminderService;

    @GetMapping("/catalog")
    public String catalog(Authentication authentication, Model model) {
        var user = currentUser.get(authentication);
        Long userId = user.getId();
        LocalDate now = LocalDate.now();

        model.addAttribute("title", "Развитие — SelfPath");
        model.addAttribute("skills", viewService.skills(userId));
        model.addAttribute("materials", viewService.materials(userId));
        model.addAttribute("mood", viewService.mood(userId, now.minusDays(30), now));
        model.addAttribute("reminders", viewService.reminders(userId));
        model.addAttribute("habits", viewService.habits(userId));
        model.addAttribute("goals", viewService.goals(userId));
        model.addAttribute("notifications", viewService.notifications(user.getUsername()));
        model.addAttribute("skillRequest", new Requests.SkillCreateRequest(null, null, 5));
        model.addAttribute("materialRequest", new Requests.MaterialCreateRequest(null, "COURSE", null));
        model.addAttribute("moodRequest", new Requests.MoodRequest(now, (short) 5, (short) 5, null));
        LocalTime time = LocalTime.now().withSecond(0).withNano(0);
        model.addAttribute("reminderRequest", new Requests.ReminderCreateRequest(null, time, null, null, null));
        return "catalog";
    }

    @PostMapping("/catalog/skills")
    public String addSkill(Authentication authentication,
                           @Valid @ModelAttribute("skillRequest") Requests.SkillCreateRequest request,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            return catalog(authentication, model);
        }
        skillService.create(currentUser.get(authentication), request.name(),
                request.description(), request.targetLevel());
        return "redirect:/catalog?skill-added";
    }

    @PostMapping("/catalog/materials")
    public String addMaterial(Authentication authentication,
                              @Valid @ModelAttribute("materialRequest") Requests.MaterialCreateRequest request,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return catalog(authentication, model);
        }
        materialService.create(currentUser.get(authentication), request.title(),
                request.type(), request.url());
        return "redirect:/catalog?material-added";
    }

    @PostMapping("/catalog/mood")
    public String addMood(Authentication authentication,
                          @Valid @ModelAttribute("moodRequest") Requests.MoodRequest request,
                          BindingResult bindingResult,
                          Model model) {
        if (bindingResult.hasErrors()) {
            return catalog(authentication, model);
        }
        moodService.save(currentUser.get(authentication), request.entryDate(),
                request.moodScore(), request.energyScore(), request.note());
        return "redirect:/catalog?mood-saved";
    }

    @PostMapping("/catalog/reminders")
    public String addReminder(Authentication authentication,
                              @Valid @ModelAttribute("reminderRequest") Requests.ReminderCreateRequest request,
                              BindingResult bindingResult,
                              Model model) {
        if (bindingResult.hasErrors()) {
            return catalog(authentication, model);
        }
        reminderService.create(currentUser.get(authentication), request.title(),
                request.remindAt(), request.daysOfWeek(), request.habitId(), request.goalId());
        return "redirect:/catalog?reminder-added";
    }
}
