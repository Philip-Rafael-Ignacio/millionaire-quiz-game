package com.example.millionairequizgame.service;

import com.example.millionairequizgame.model.Question;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class LifelineService {

    private static final char[] CHOICE_LETTERS = {'A', 'B', 'C', 'D'};
    private final Random random = new Random();

    //50:50 — Randomly selects up to 2 currently active wrong answer indices (0–3).

    public List<Integer> getFiftyFiftyEliminations(Question question, boolean[] eliminated) {
        int correctIndex = question.getCorrectIndex();
        List<Integer> wrongIndices = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            if (i != correctIndex && !eliminated[i]) {
                wrongIndices.add(i);
            }
        }

        Collections.shuffle(wrongIndices, random);
        int count = Math.min(2, wrongIndices.size());
        return new ArrayList<>(wrongIndices.subList(0, count));
    }

    //Phone a Friend — Generates a difficulty-scaled hint and never suggests an eliminated option.

    public String getPhoneAFriendHint(Question question, int questionIndex, boolean[] eliminated) {
        int correctIndex = question.getCorrectIndex();
        List<Integer> activeWrong = new ArrayList<>();

        for (int i = 0; i < 4; i++) {
            if (i != correctIndex && !eliminated[i]) {
                activeWrong.add(i);
            }
        }

        double accuracy;
        if (questionIndex < 5) {
            accuracy = 0.90; // Easy: high confidence
        } else if (questionIndex < 10) {
            accuracy = 0.78; // Intermediate: moderate confidence
        } else {
            accuracy = 0.65; // Hard: lower confidence
        }

        boolean pickCorrect = activeWrong.isEmpty() || random.nextDouble() < accuracy;
        int chosenIndex = pickCorrect
                ? correctIndex
                : activeWrong.get(random.nextInt(activeWrong.size()));

        char letter = CHOICE_LETTERS[chosenIndex];
        String choiceText = question.getChoice(chosenIndex);

        if (questionIndex < 5) {
            return String.format("Friend: \"I'm 95%% sure the answer is %c (%s)!\"", letter, choiceText);
        } else if (questionIndex < 10) {
            return String.format("Friend: \"I'm fairly confident it's %c (%s), around 75%% sure.\"", letter, choiceText);
        } else {
            return String.format("Friend: \"That's tough... I'm leaning toward %c (%s), maybe 60%% sure.\"", letter, choiceText);
        }
    }


     //Ask the Audience — Generates 4 percentages summing to 100%. Any option eliminated by 50:50 gets 0%.

    public int[] getAudiencePercentages(Question question, int questionIndex, boolean[] eliminated) {
        int correctIndex = question.getCorrectIndex();
        int[] percentages = new int[4];

        List<Integer> activeIndices = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            if (!eliminated[i]) {
                activeIndices.add(i);
            }
        }

        if (activeIndices.isEmpty()) {
            return percentages;
        }
        if (activeIndices.size() == 1) {
            percentages[activeIndices.get(0)] = 100;
            return percentages;
        }

        double[] weights = new double[4];
        int highestWeightIndex = correctIndex;

        for (int idx : activeIndices) {
            if (idx == correctIndex) {
                if (questionIndex < 5) {
                    weights[idx] = 55 + random.nextInt(25); // Easy: strong majority
                } else if (questionIndex < 10) {
                    weights[idx] = 40 + random.nextInt(22); // Intermediate: clear lead
                } else {
                    weights[idx] = 28 + random.nextInt(20); // Hard: closer split
                }
            } else {
                int wrongSpread = (questionIndex >= 10) ? 32 : 20;
                weights[idx] = 4 + random.nextInt(wrongSpread);
            }

            if (weights[idx] > weights[highestWeightIndex]) {
                highestWeightIndex = idx;
            }
        }

        double totalWeight = 0;
        for (int idx : activeIndices) {
            totalWeight += weights[idx];
        }

        int sum = 0;
        for (int idx : activeIndices) {
            percentages[idx] = (int) Math.round((weights[idx] / totalWeight) * 100.0);
            sum += percentages[idx];
        }

        // Adjust rounding so all 4 percentages is exactly equal to  100%
        percentages[highestWeightIndex] += (100 - sum);
        return percentages;
    }

    public String formatAudiencePoll(int[] percentages) {
        return String.format(
                "Audience Poll:   A: %d%%   |   B: %d%%   |   C: %d%%   |   D: %d%%",
                percentages[0], percentages[1], percentages[2], percentages[3]
        );
    }

    public char getChoiceLetter(int index) {
        return CHOICE_LETTERS[index];
    }
}