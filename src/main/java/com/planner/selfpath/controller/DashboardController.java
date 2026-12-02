package com.planner.selfpath.controller;

import com.planner.selfpath.service.ViewService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;

@Controller
@RequiredArgsConstructor
public class DashboardController {

    private final ViewService viewService;
    private final CurrentUser currentUser;

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("title", "Главная — SelfPath");
        model.addAttribute("dashboard", viewService.dashboard(currentUser.get(authentication).getId()));
        model.addAttribute("username", authentication.getName());
        model.addAttribute("today", LocalDate.now());
        return "dashboard";
    }
}
