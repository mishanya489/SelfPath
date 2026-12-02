package com.planner.selfpath.controller;

import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("title", "Регистрация — SelfPath");
        model.addAttribute("registerRequest", new Requests.RegisterRequest(null, null, null, null, null));
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("registerRequest") Requests.RegisterRequest request,
                           BindingResult bindingResult,
                           Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("title", "Регистрация — SelfPath");
            return "register";
        }
        try {
            userService.register(request.username(), request.email(), request.password(),
                    request.firstName(), request.lastName());
        } catch (IllegalArgumentException ex) {
            model.addAttribute("title", "Регистрация — SelfPath");
            model.addAttribute("error", ex.getMessage());
            return "register";
        }
        return "redirect:/login?registered";
    }

    @GetMapping("/login")
    public String loginForm(Model model) {
        model.addAttribute("title", "Вход — SelfPath");
        return "login";
    }
}
