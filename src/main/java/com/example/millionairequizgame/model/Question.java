package com.example.millionairequizgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Question {
    private final String prompt;
    private final String[] choices; // Always length 4: index 0=A, 1=B, 2=C, 3=D
    private final int correctIndex;

    /**
     * Constructs a validated four-choice question.
     *
     * @param prompt       the question text displayed to the player
     * @param choices      an array of exactly 4 answer option strings (A through D)
     * @param correctIndex the zero-based index (0–3) of the correct option in {@code choices}
     * @throws IllegalArgumentException if {@code choices} does not have length 4 or {@code correctIndex} is out of bounds
     */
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
     * Returns a new {@link Question} instance with the four answer choices randomly
     * reordered and {@code correctIndex} updated to match the correct answer's new position.
     *
     * @return a shuffled copy of this question
     */
    public Question shuffledCopy() {
        String correctText = choices[correctIndex];
        List<String> shuffled = new ArrayList<>(List.of(choices));
        Collections.shuffle(shuffled);

        int newCorrectIndex = shuffled.indexOf(correctText);
        return new Question(prompt, shuffled.toArray(new String[0]), newCorrectIndex);
    }

    /** Returns the question prompt text. */
    public String getPrompt() {
        return prompt;
    }

    /** Returns the array of four answer choices (indices 0–3). */
    public String[] getChoices() {
        return choices;
    }

    /** Returns the answer choice text at the specified zero-based index (0=A, 1=B, 2=C, 3=D). */
    public String getChoice(int index) {
        return choices[index];
    }

    /** Returns the zero-based index (0–3) of the correct answer choice. */
    public int getCorrectIndex() {
        return correctIndex;
    }

    /** Checks whether the player's selected zero-based option index matches the correct answer. */
    public boolean isCorrect(int selectedIndex) {
        return selectedIndex == correctIndex;
    }
}