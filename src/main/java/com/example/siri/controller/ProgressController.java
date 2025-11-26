package com.example.siri.controller;

import com.example.siri.model.Progress;
import com.example.siri.repository.QuizRepository;
import com.example.siri.service.QuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class ProgressController {

    private final QuizService quizService;
    private final QuizRepository quizRepo;

    public ProgressController(QuizService quizService, QuizRepository quizRepo) {
        this.quizService = quizService;
        this.quizRepo = quizRepo;
    }

    @GetMapping("/progress")
    public String viewProgress(Model model) {
        Long userId = 1L; // placeholder user
        List<Progress> progress = quizService.getProgressForUser(userId);
        model.addAttribute("progressList", progress);
        model.addAttribute("quizRepo", quizRepo); // to get quiz title in template
        // fetch user to show points & level
        quizService.getUser(userId).ifPresent(user -> {
            model.addAttribute("userPoints", user.getPoints());
            model.addAttribute("userLevel", user.getLevel());
            model.addAttribute("userName", user.getName());
        });
        return "progress";
    }
}
