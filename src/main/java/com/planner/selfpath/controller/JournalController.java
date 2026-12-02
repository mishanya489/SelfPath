package com.planner.selfpath.controller;

import com.planner.selfpath.dto.Requests;
import com.planner.selfpath.service.JournalService;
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

@Controller
@RequiredArgsConstructor
public class JournalController {

    private final CurrentUser currentUser;
    private final ViewService viewService;
    private final JournalService journalService;

    @GetMapping("/journal")
    public String journal(Authentication authentication, Model model) {
        Long userId = currentUser.get(authentication).getId();
        model.addAttribute("title", "Дневник — SelfPath");
        model.addAttribute("entries", viewService.journal(userId));
        model.addAttribute("journalRequest",
                new Requests.JournalRequest(LocalDate.now(), "", "", (short) 5));
        return "journal";
    }

    @PostMapping("/journal")
    public String save(Authentication authentication,
                       @Valid @ModelAttribute("journalRequest") Requests.JournalRequest request,
                       BindingResult bindingResult,
                       Model model) {
        if (bindingResult.hasErrors()) {
            return journal(authentication, model);
        }
        journalService.createOrUpdate(currentUser.get(authentication), request.entryDate(),
                request.title(), request.content(), request.moodScore());
        return "redirect:/journal?saved";
    }
}
