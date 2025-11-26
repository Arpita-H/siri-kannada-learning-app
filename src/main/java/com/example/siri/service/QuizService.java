package com.example.siri.service;

import com.example.siri.model.Question;
import com.example.siri.model.Progress;
import com.example.siri.model.User;
import com.example.siri.repository.ProgressRepository;
import com.example.siri.repository.QuestionRepository;
import com.example.siri.repository.QuizRepository;
import com.example.siri.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class QuizService {

    private final QuizRepository quizRepo;
    private final QuestionRepository questionRepo;
    private final ProgressRepository progressRepo;
    private final UserRepository userRepo;

    public QuizService(QuizRepository quizRepo,
                       QuestionRepository questionRepo,
                       ProgressRepository progressRepo,
                       UserRepository userRepo) {
        this.quizRepo = quizRepo;
        this.questionRepo = questionRepo;
        this.progressRepo = progressRepo;
        this.userRepo = userRepo;
    }

    public List<com.example.siri.model.Quiz> listAll() {
        return quizRepo.findAll();
    }

    public Optional<com.example.siri.model.Quiz> getQuiz(Long id) {
        return quizRepo.findById(id);
    }

    public List<Question> getQuestions(Long quizId) {
        return questionRepo.findByQuizId(quizId);
    }
    public List<Progress> getProgressForUser(Long userId) {
        return progressRepo.findByUserId(userId);
    }

    public Optional<User> getUser(Long userId) {
        return userRepo.findById(userId);
    }
    /**
     * Evaluate submitted answers, save Progress, and update user points.
     *
     * @param userId  id of user (use placeholder or session value)
     * @param quizId  id of quiz
     * @param answers map where key=questionId, value=selectedAnswer
     * @return score as percentage (0-100)
     */
    @Transactional
    public int evaluateAndSave(Long userId, Long quizId, Map<Long, String> answers) {
        List<Question> questions = questionRepo.findByQuizId(quizId);
        if (questions == null || questions.isEmpty()) return 0;

        int correct = 0;
        for (Question q : questions) {
            String submitted = answers.get(q.getId());
            if (submitted != null && submitted.trim().equalsIgnoreCase(q.getCorrectAnswer().trim())) {
                correct++;
            }
        }

        int score = (int) Math.round(((double) correct / questions.size()) * 100.0);

        // Save progress
        Progress p = new Progress();
        p.setUserId(userId);
        p.setQuizId(quizId);
        p.setScore(score);
        p.setCompleted(score >= 50); // passing threshold 50%
        p.setCompletedAt(LocalDateTime.now());
        progressRepo.save(p);

        // Update user points (simple logic)
        Optional<User> userOpt = userRepo.findById(userId);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            int add = Math.max(1, score / 10); // give at least 1 point
            user.setPoints(user.getPoints() + add);
            // optional: level up logic
            if (user.getPoints() >= 100) {
                user.setLevel(user.getLevel() + 1);
                user.setPoints(user.getPoints() - 100);
            }
            userRepo.save(user);
        }

        return score;
    }
}
