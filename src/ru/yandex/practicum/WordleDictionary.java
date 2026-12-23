package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

public class WordleDictionary {

    public static final int WORD_LENGTH = 5;
    private static final Pattern WORD_PATTERN = Pattern.compile("[а-я]{" + WORD_LENGTH + "}");

    private final List<String> words;
    private final Set<String> wordSet;

    public WordleDictionary(List<String> words, PrintWriter log) throws DictionaryException {
        Set<String> normalizedWords = new LinkedHashSet<>();
        for (String word : words) {
            String normalized = normalize(word);
            if (isValidWord(normalized)) {
                normalizedWords.add(normalized);
            }
        }

        if (normalizedWords.isEmpty()) {
            throw new DictionaryException("Словарь не содержит подходящих слов.");
        }

        this.words = List.copyOf(normalizedWords);
        this.wordSet = Set.copyOf(normalizedWords);
        log.println("Подходящих слов в словаре: " + this.words.size());
    }

    public static String normalize(String word) {
        return word == null ? "" : word.strip().toLowerCase(Locale.ROOT).replace('ё', 'е');
    }

    public static boolean isValidWord(String word) {
        return word != null && WORD_PATTERN.matcher(word).matches();
    }

    public boolean contains(String word) {
        return wordSet.contains(normalize(word));
    }

    public List<String> getWords() {
        return words;
    }

    public String getRandomWord() {
        return words.get(ThreadLocalRandom.current().nextInt(words.size()));
    }

    // Оба слова должны быть нормализованы и состоять из пяти русских букв.
    static String compareWords(String guess, String answer) {
        StringBuilder feedback = new StringBuilder("-".repeat(WORD_LENGTH));
        int[] remainingLetters = new int['я' - 'а' + 1];

        // Сначала учитываем точные совпадения, оставляя только свободные буквы ответа.
        for (int i = 0; i < WORD_LENGTH; i++) {
            if (guess.charAt(i) == answer.charAt(i)) {
                feedback.setCharAt(i, '+');
            } else {
                remainingLetters[answer.charAt(i) - 'а']++;
            }
        }

        for (int i = 0; i < WORD_LENGTH; i++) {
            int letter = guess.charAt(i) - 'а';
            if (feedback.charAt(i) == '-' && remainingLetters[letter] > 0) {
                feedback.setCharAt(i, '^');
                remainingLetters[letter]--;
            }
        }

        return feedback.toString();
    }
}
