package com.example.siri.controller;

import com.example.siri.model.Question;
import com.example.siri.model.Quiz;
import com.example.siri.repository.QuestionRepository;
import com.example.siri.repository.QuizRepository;
import com.example.siri.service.QuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/quizzes")
public class QuizController {

    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;
    private final QuizService quizService;

    public QuizController(QuizRepository quizRepo, QuestionRepository questionRepo, QuizService quizService) {
        this.quizRepo = quizRepo;
        this.questionRepo = questionRepo;
        this.quizService = quizService;
    }

    @GetMapping
    public String list(Model model) {
        List<Quiz> quizzes = quizRepo.findAll();
        model.addAttribute("quizzes", quizzes);
        return "quiz-list";
    }

    @GetMapping("/{id}")
    public String takeQuiz(@PathVariable Long id, Model model) {
        Optional<Quiz> qOpt = quizRepo.findById(id);
        if (qOpt.isEmpty()) {
            return "redirect:/quizzes";
        }
        Quiz quiz = qOpt.get();
        List<Question> questions = questionRepo.findByQuizId(id);
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        return "quiz-take";
    }

    @PostMapping("/{id}/submit")
    public String submitQuiz(@PathVariable Long id,
                             @RequestParam Map<String, String> formData,
                             Model model) {
        // NOTE: placeholder userId 1L (we'll add auth later)
        Long userId = 1L;
        Map<Long, String> answers = new HashMap<>();
        formData.forEach((k, v) -> {
            if (k.startsWith("q_")) {
                try {
                    Long qid = Long.valueOf(k.substring(2));
                    answers.put(qid, v);
                } catch (NumberFormatException ignored) {
                }
            }
        });

        int score = quizService.evaluateAndSave(userId, id, answers);
        model.addAttribute("score", score);
        model.addAttribute("quizId", id);

        // fetch updated user points & level
        quizService.getUser(userId).ifPresent(user -> {
            model.addAttribute("userPoints", user.getPoints());
            model.addAttribute("userLevel", user.getLevel());
        });

        return "quiz-result";
    }
}
