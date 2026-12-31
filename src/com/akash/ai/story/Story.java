package com.akash.ai.story;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** The stories, and the one place that cuts a story into sentences and words. */
final class Story {

    static final String ONCE_UPON_A_TIME = """
            Once upon a time in a forest lived a girl named little red riding hood.
            She lived with her mother on one side of the forest.
            """;

    static final String WOLF = """
            In a forest lived a girl. The girl lived with her mother.
            The girl loved her grandma. Grandma lay in bed.
            Grandma had small ears. A wolf lived in the forest.
            The wolf had sharp teeth. The wolf ate grandma.
            The wolf lay in bed. The wolf had big ears.
            The wolf wore a nightcap. Grandma wore a nightcap.
            """;

    private Story() {
    }

    /** "The wolf ate grandma. The wolf lay in bed." → [the, wolf, ate, grandma], [the, wolf, lay, in, bed] */
    static List<String[]> sentences(String text) {
        List<String[]> sentences = new ArrayList<>();

        for (String sentence : text.toLowerCase(Locale.ROOT).split("[.!?]+")) {
            String cleaned = sentence.replaceAll("[^a-z\\s]", " ").strip();
            if (!cleaned.isEmpty()) {
                sentences.add(cleaned.split("\\s+"));
            }
        }

        return sentences;
    }
}
