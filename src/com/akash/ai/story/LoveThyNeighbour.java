package com.akash.ai.story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Which words are alike? The ones that keep the same company. */
public class LoveThyNeighbour {

    record WordCard(String word, Map<String, Integer> neighbourScores) {
    }

    /** How many words to look at on each side. With 1, the wolf is most like the girl. With 5, grandma. */
    static final int WINDOW_LENGTH = 5;

    public static void main(String[] args) {
        List<WordCard> cards = createCards(Story.WOLF, WINDOW_LENGTH);

        for (WordCard card : cards) {
            System.out.println("Word: " + card.word());
            System.out.println("Card: " + card.neighbourScores());
            System.out.println("Top 5 similar words:");

            similarities(card, cards).entrySet().stream()
                    .filter(entry -> entry.getValue() > 0)
                    .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                    .limit(5)
                    .forEach(entry -> System.out.printf(
                            Locale.ROOT, "  %-10s %.2f%n",
                            entry.getKey(), entry.getValue()));

            System.out.println();
        }
    }

    static Map<String, Map<String, Integer>> findNeighbours(String text, int window) {
        if (window < 0) {
            throw new IllegalArgumentException("window must be zero or greater");
        }

        Map<String, Map<String, Integer>> counts = new LinkedHashMap<>();

        for (String[] words : Story.sentences(text)) {
            for (int i = 0; i < words.length; i++) {
                Map<String, Integer> neighbours = counts.computeIfAbsent(words[i], key -> new LinkedHashMap<>());

                int first = i - Math.min(window, i);
                int last = i + Math.min(window, words.length - 1 - i);

                for (int j = first; j <= last; j++) {
                    if (j != i) {
                        neighbours.merge(words[j], 1, Integer::sum);
                    }
                }
            }
        }

        return counts;
    }

    static List<WordCard> createCards(String text, int window) {
        List<WordCard> cards = new ArrayList<>();
        findNeighbours(text, window).forEach((word, neighbours) -> cards.add(new WordCard(word, neighbours)));
        return cards;
    }

    /** One card compared with every other card. */
    static Map<String, Double> similarities(WordCard card, List<WordCard> cards) {
        Map<String, Double> similarities = new LinkedHashMap<>();

        for (WordCard other : cards) {
            if (!other.word().equals(card.word())) {
                similarities.put(other.word(), cosine(card.neighbourScores(), other.neighbourScores()));
            }
        }

        return similarities;
    }

    /** Multiply the matching columns and add them up, then divide by length × length. */
    static double cosine(Map<String, Integer> a, Map<String, Integer> b) {
        double dotProduct = 0.0;
        double squaredLengthA = 0.0;
        double squaredLengthB = 0.0;

        for (Map.Entry<String, Integer> entry : a.entrySet()) {
            double countA = entry.getValue();
            double countB = b.getOrDefault(entry.getKey(), 0);

            dotProduct += countA * countB;
            squaredLengthA += countA * countA;
        }

        for (double countB : b.values()) {
            squaredLengthB += countB * countB;
        }

        if (squaredLengthA == 0.0 || squaredLengthB == 0.0) {
            return 0.0;
        }

        return dotProduct / (Math.sqrt(squaredLengthA) * Math.sqrt(squaredLengthB));
    }
}
