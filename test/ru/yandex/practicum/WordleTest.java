package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {

    private PrintWriter log;

    @BeforeEach
    void setUp() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void invalidInputDoesNotConsumeAttempts() throws DictionaryException {
        WordleGame game = createGame("герой", "гонец");

        String output = play(game, "hello\nкот\nмаска\nгонец\nГЕРОЙ\n");

        assertTrue(output.contains("Введите слово из пяти русских букв."));
        assertTrue(output.contains("Слово «маска» отсутствует в словаре."));
        assertTrue(output.contains("+^-^-"));
        assertTrue(output.contains("Вы угадали слово!"));
        assertTrue(output.contains("Загаданное слово: герой"));
        assertEquals(4, game.getSteps());
    }

    @Test
    void emptyLinePlaysComputerHint() throws DictionaryException {
        WordleGame game = createGame("герой");

        String output = play(game, "\n");

        assertTrue(output.contains("Подсказка: герой"));
        assertTrue(output.contains("+++++"));
        assertTrue(game.isWon());
        assertEquals(5, game.getSteps());
    }

    @Test
    void gameEndsAfterSixIncorrectGuesses() throws DictionaryException {
        WordleGame game = createGame("герой", "гонец");

        String output = play(game, "гонец\n".repeat(7));

        assertTrue(output.contains("Попытки закончились."));
        assertTrue(output.contains("Загаданное слово: герой"));
        assertFalse(game.isWon());
        assertEquals(0, game.getSteps());
        assertEquals(6, game.getHistory().size());
    }

    @Test
    void endOfInputExitsGracefully() throws DictionaryException {
        WordleGame game = createGame("герой");

        String output = play(game, "");

        assertTrue(output.contains("Ввод завершён."));
        assertTrue(output.contains("Загаданное слово: герой"));
        assertEquals(6, game.getSteps());
    }

    private WordleGame createGame(String... words) throws DictionaryException {
        WordleDictionary dictionary = new WordleDictionary(List.of(words), log);
        return new WordleGame(dictionary, "герой", log);
    }

    private String play(WordleGame game, String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try (Scanner scanner = new Scanner(input);
             PrintStream output = new PrintStream(buffer, true, StandardCharsets.UTF_8)) {
            Wordle.play(game, scanner, output);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
