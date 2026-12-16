package com.skillswap.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping("/")
    public String homePage() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/register")
    public String registerPage() {
        return "register";
    }

    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard";
    }

    @GetMapping("/skills")
    public String skillsPage() {
        return "skills";
    }

    @GetMapping("/my-skills")
    public String mySkillsPage() {
        return "my-skills";
    }

    @GetMapping("/matches")
    public String matchesPage() {
        return "matches";
    }

    @GetMapping("/exchange-requests")
    public String exchangeRequestsPage() {
        return "exchange-requests";
    }

    @GetMapping("/feedback")
    public String feedbackPage() {
        return "feedback";
    }

    @GetMapping("/profile")
    public String profilePage() {
        return "profile";
    }
}