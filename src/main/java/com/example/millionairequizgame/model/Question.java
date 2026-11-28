package com.example.millionairequizgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {
    private final String prompt;
    private final String[] choices; // Always length 4: index 0=A, 1=B, 2=C, 3=D
    private final int correctIndex;

    public Question(String prompt, String[] choices, int correctIndex) {
        if (choices == null || choices.length != 4) {
            throw new IllegalArgumentException("Each question must have exactly 4 choices.");
        }
        if (correctIndex < 0 || correctIndex > 3) {
            throw new IllegalArgumentException("Correct index must be between 0 and 3.");
        }
        this.prompt = prompt;
        this.choices = choices;
        this.correctIndex = correctIndex;
    }

    /**
     * Returns a new Question with the 4 choices shuffled and correctIndex updated accordingly.
     */
    public Question shuffledCopy() {
        String correctText = choices[correctIndex];
        List<String> shuffled = new ArrayList<>(List.of(choices));
        Collections.shuffle(shuffled);

        int newCorrectIndex = shuffled.indexOf(correctText);
        return new Question(prompt, shuffled.toArray(new String[0]), newCorrectIndex);
    }

    public String getPrompt() {
        return prompt;
    }

    public String[] getChoices() {
        return choices;
    }

    public String getChoice(int index) {
        return choices[index];
    }

    public int getCorrectIndex() {
        return correctIndex;
    }

    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctIndex;
    }
}