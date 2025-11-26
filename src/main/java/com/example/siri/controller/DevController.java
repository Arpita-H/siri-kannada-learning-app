package com.example.siri.controller;

import com.example.siri.repository.QuizRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class DevController {
    private final QuizRepository quizRepo;
    public DevController(QuizRepository quizRepo){ this.quizRepo = quizRepo; }

    @GetMapping("/dev/quizzes")
    public Object quizzes(){ return quizRepo.findAll(); }
}
