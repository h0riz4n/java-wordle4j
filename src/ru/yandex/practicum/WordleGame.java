package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class WordleGame {

    public static final int MAX_STEPS = 6;

    private final String answer;
    private final WordleDictionary dictionary;
    private final PrintWriter log;
    private final List<Move> history = new ArrayList<>();

    private int steps = MAX_STEPS;
    private boolean won;
    private List<String> candidates;

    public WordleGame(WordleDictionary dictionary, PrintWriter log) {
        this(dictionary, dictionary.getRandomWord(), log);
    }

    WordleGame(WordleDictionary dictionary, String answer, PrintWriter log) {
        this.answer = WordleDictionary.normalize(answer);
        if (!dictionary.contains(this.answer)) {
            throw new IllegalArgumentException("Загаданное слово отсутствует в словаре.");
        }

        this.dictionary = dictionary;
        this.log = log;
        this.candidates = dictionary.getWords();
        log.println("Начало игры. Ответ: " + this.answer + ", попыток: " + steps
                + ", вариантов: " + candidates.size());
    }

    public String makeMove(String input) throws InvalidWordException, WordNotFoundInDictionary {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена.");
        }

        String word = WordleDictionary.normalize(input);
        if (!WordleDictionary.isValidWord(word)) {
            throw new InvalidWordException();
        }
        if (!dictionary.contains(word)) {
            throw new WordNotFoundInDictionary(word);
        }

        String feedback = WordleDictionary.compareWords(word, answer);

        // Каждый оставшийся вариант должен давать ту же подсказку на новый ход.
        // Предыдущие ходы уже учтены при формировании списка кандидатов.
        List<String> remaining = candidates.stream()
                .filter(candidate -> WordleDictionary.compareWords(word, candidate).equals(feedback))
                .toList();

        if (!remaining.contains(answer)) {
            throw new IllegalStateException("При фильтрации вариантов потеряно загаданное слово.");
        }

        candidates = remaining;
        history.add(new Move(word, feedback));
        steps--;
        won = word.equals(answer);

        log.println("Ход: " + word + ", результат: " + feedback
                + ", попыток осталось: " + steps + ", вариантов: " + candidates.size());

        return feedback;
    }

    public String getHint() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена.");
        }
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Нет подходящих вариантов ответа.");
        }

        String hint = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        log.println("Подсказка: " + hint);
        return hint;
    }

    public int getSteps() {
        return steps;
    }

    public String getAnswer() {
        return answer;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isFinished() {
        return won || steps == 0;
    }

    public List<Move> getHistory() {
        return List.copyOf(history);
    }

    public record Move(String word, String feedback) {
    }

}
