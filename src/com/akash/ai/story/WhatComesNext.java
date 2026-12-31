package com.akash.ai.story;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.function.Function;

/** Which word comes next? Count what followed each word in the story, then pick one. */
public class WhatComesNext {

    static final int MAX_WORDS = 10;
    static final Random RANDOM = new Random();

    public static void main(String[] args) {
        Map<String, Map<String, Integer>> nextWords = findNextWords(Story.ONCE_UPON_A_TIME);
        System.out.println("After \"a\": " + nextWords.get("a"));

        System.out.println("\nAlways the most likely word:");
        System.out.println("  " + writeStory("Once", nextWords, WhatComesNext::pickMostLikely));

        System.out.println("\nPicked from a hat:");
        for (int i = 0; i < 5; i++) {
            System.out.println("  " + writeStory("Once", nextWords, WhatComesNext::pickFromHat));
        }

        System.out.println("\nThe wolf story, most likely word:");
        System.out.println("  " + writeStory("The wolf", findNextWords(Story.WOLF), WhatComesNext::pickMostLikely));
    }

    /** For each word, the words that came straight after it and how often. */
    static Map<String, Map<String, Integer>> findNextWords(String text) {
        Map<String, Map<String, Integer>> counts = new LinkedHashMap<>();

        for (String[] words : Story.sentences(text)) {
            for (int i = 0; i + 1 < words.length; i++) {
                counts.computeIfAbsent(words[i], key -> new LinkedHashMap<>())
                        .merge(words[i + 1], 1, Integer::sum);
            }
        }

        return counts;
    }

    /** Adds one word at a time, looking back at the last word only. Stops when nothing ever followed it. */
    static String writeStory(String prompt, Map<String, Map<String, Integer>> nextWords,
            Function<Map<String, Integer>, String> picker) {
        List<String[]> sentences = Story.sentences(prompt);
        if (sentences.isEmpty()) {
            return prompt;
        }

        List<String> story = new ArrayList<>(List.of(prompt.strip()));
        String[] lastSentence = sentences.getLast();
        String lastWord = lastSentence[lastSentence.length - 1];

        for (int i = 0; i < MAX_WORDS; i++) {
            Map<String, Integer> candidates = nextWords.get(lastWord);
            if (candidates == null) {
                break;
            }

            lastWord = picker.apply(candidates);
            story.add(lastWord);
        }

        return String.join(" ", story);
    }

    /** The highest count wins. In a tie, the one seen first in the story. */
    static String pickMostLikely(Map<String, Integer> candidates) {
        String winner = null;
        int highestCount = 0;

        for (Map.Entry<String, Integer> candidate : candidates.entrySet()) {
            if (candidate.getValue() > highestCount) {
                highestCount = candidate.getValue();
                winner = candidate.getKey();
            }
        }

        return winner;
    }

    /** A raffle: a word seen twice gets two tickets. */
    static String pickFromHat(Map<String, Integer> candidates) {
        int tickets = candidates.values().stream().mapToInt(Integer::intValue).sum();
        int ticket = RANDOM.nextInt(tickets);

        for (Map.Entry<String, Integer> candidate : candidates.entrySet()) {
            ticket -= candidate.getValue();
            if (ticket < 0) {
                return candidate.getKey();
            }
        }

        throw new IllegalStateException("no candidates to pick from");
    }
}
