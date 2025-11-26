package com.example.siri.loader;

import com.example.siri.model.*;
import com.example.siri.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Component
public class DataLoader implements CommandLineRunner {

    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;
    private final UserRepository userRepo;

    public DataLoader(QuizRepository quizRepo, QuestionRepository questionRepo, UserRepository userRepo) {
        this.quizRepo = quizRepo; this.questionRepo = questionRepo; this.userRepo = userRepo;
    }

    @Override
    public void run(String... args) throws Exception {
        // create a sample user
        User u = new User("Test User", "test@example.com");
        userRepo.save(u);

        // create a quiz
        Quiz q = new Quiz("Basic Kannada - Fruits");
        quizRepo.save(q);

        // MCQ question
        Question q1 = new Question(
                "What is 'Mango' in Kannada?",
                Arrays.asList("ಮಾವು","ಸೇಬು","ಬಾಳೆಹಣ್ಣು"),
                "ಮಾವು",
                "MCQ"
        );
        q1.setQuiz(q);
        questionRepo.save(q1);

        // True/False question
        Question q2 = new Question(
                "Banana in Kannada is 'ಬಾಳೆಹಣ್ಣು'.",
                null,
                "True",
                "TF"
        );
        q2.setQuiz(q);
        questionRepo.save(q2);
    }
}
