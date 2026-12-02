package com.planner.selfpath.controller;

import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.service.GoalProgressService;
import com.planner.selfpath.service.GoalService;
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

@Controller
@RequiredArgsConstructor
public class GoalController {

    private final CurrentUser currentUser;
    private final ViewService viewService;
    private final GoalService goalService;
    private final GoalProgressService goalProgressService;

    @GetMapping("/goals")
    public String goals(Authentication authentication, Model model) {
        Long userId = currentUser.get(authentication).getId();
        model.addAttribute("title", "Цели — SelfPath");
        model.addAttribute("goals", viewService.goals(userId));
        model.addAttribute("categories", viewService.categories());
        model.addAttribute("goalRequest", new Requests.GoalCreateRequest(null, null, null, null));
        return "goals";
    }

    @PostMapping("/goals")
    public String create(Authentication authentication,
                         @Valid @ModelAttribute("goalRequest") Requests.GoalCreateRequest request,
                         BindingResult bindingResult,
                         Model model) {
        if (bindingResult.hasErrors()) {
            return goals(authentication, model);
        }
        goalService.createGoal(currentUser.get(authentication), request.title(), request.description(),
                request.categoryName(), request.deadline());
        return "redirect:/goals";
    }

    @PostMapping("/goals/{id}/progress")
    public String progress(@PathVariable Long id, @RequestParam int delta) {
        goalProgressService.changeProgressWithRetry(id, delta);
        return "redirect:/goals?updated";
    }
}
