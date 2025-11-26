package com.example.siri.model;

import jakarta.persistence.*;
import java.util.List;

@Entity
public class Question {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Quiz quiz;

    @Column(length = 1000)
    private String text;

    @ElementCollection
    private List<String> options; // for MCQ; null for TF

    private String correctAnswer; // e.g., "option text" or "True"/"False"
    private String type; // "MCQ" or "TF"

    public Question() {}
    public Question(String text, List<String> options, String correctAnswer, String type) {
        this.text = text; this.options = options; this.correctAnswer = correctAnswer; this.type = type;
    }

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Quiz getQuiz() { return quiz; }
    public void setQuiz(Quiz quiz) { this.quiz = quiz; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public List<String> getOptions() { return options; }
    public void setOptions(List<String> options) { this.options = options; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
