package com.akash.ai.tokenizer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class TokenizerFindNeighbour {
    record Pair(String left, String right) {
    }

    public static void main(String[] args) {
        String input = "dad had bad dadbod play playing staging stage staggering stag stagging";
        List<List<String>> words = toLetters(input);

        for (int round = 1; round <= 50; round++) {
            Map<Pair, Integer> counts = countPairs(words);
            Pair winner = getWinningPair(counts);

            // A pair seen only once isn't a pattern, so stop there.
            if (winner == null || counts.get(winner) < 2) {
                break;
            }

            for (List<String> word : words) {
                joinPair(word, winner);
            }

            System.out.println("Round " + round + ": " + winner + " -> " + words);
        }
    }

    private static List<List<String>> toLetters(String input) {
        List<List<String>> words = new ArrayList<>();

        for (String word : input.split("\\s+")) {
            if (!word.isEmpty()) {
                List<String> letters = new ArrayList<>();
                for (int i = 0; i < word.length(); i++) {
                    letters.add(String.valueOf(word.charAt(i)));
                }
                words.add(letters);
            }
        }
        return words;
    }

    // LinkedHashMap keeps the order pairs were first seen, so ties are always settled the same way.
    private static Map<Pair, Integer> countPairs(List<List<String>> words) {
        Map<Pair, Integer> counts = new LinkedHashMap<>();

        for (List<String> word : words) {
            for (int i = 1; i < word.size(); i++) {
                Pair pair = new Pair(word.get(i - 1), word.get(i));
                counts.merge(pair, 1, Integer::sum);
            }
        }
        return counts;
    }

    private static void joinPair(List<String> word, Pair winner) {
        for (int i = 0; i + 1 < word.size(); i++) {
            if (word.get(i).equals(winner.left())
                    && word.get(i + 1).equals(winner.right())) {
                word.set(i, winner.left() + winner.right());
                word.remove(i + 1);
            }
        }
    }

    private static Pair getWinningPair(Map<Pair, Integer> counts) {
        Pair winningPair = null;
        int maxCount = 0;
        for (Map.Entry<Pair, Integer> entry : counts.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                winningPair = entry.getKey();
            }
        }

        return winningPair;
    }
}
