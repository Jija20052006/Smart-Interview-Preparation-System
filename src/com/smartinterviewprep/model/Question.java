package com.smartinterviewprep.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One multiple-choice quiz item with exactly four options and a single correct answer string.
 */
public class Question {

    private String category;
    private String question;
    private String op1, op2, op3, op4;
    private String correctAnswer;

    public Question(String category, String question,
                    String op1, String op2, String op3, String op4,
                    String correctAnswer) {

        this.category = category;
        this.question = question;
        this.op1 = op1;
        this.op2 = op2;
        this.op3 = op3;
        this.op4 = op4;
        this.correctAnswer = correctAnswer;
    }

    public boolean isCorrect(String selectedAnswer) {
    return correctAnswer.equals(selectedAnswer);
}

    // getters (important)
    public String getQuestion() { return question; }
    public String getOp1() { return op1; }
    public String getOp2() { return op2; }
    public String getOp3() { return op3; }
    public String getOp4() { return op4; }
    
    public String getCorrectAnswer() { return correctAnswer; }
}
