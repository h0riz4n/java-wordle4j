package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WordleGameTest {

    private WordleDictionary dictionary;
    private PrintWriter log;
    private WordleGame game;

    @BeforeEach
    void setUp() throws DictionaryException {
        log = new PrintWriter(System.out, true);
        dictionary = new WordleDictionary(
                List.of("маска", "касса", "ласка", "масло", "гонец", "герой", "ершик"), log);
        game = new WordleGame(dictionary, "маска", log);
    }

    @Test
    void startsWithSixAttemptsAndDictionaryAnswer() {
        WordleGame randomGame = new WordleGame(dictionary, log);

        assertEquals(6, randomGame.getSteps());
        assertFalse(randomGame.isFinished());
        assertTrue(dictionary.contains(randomGame.getAnswer()));
        assertTrue(dictionary.contains(randomGame.getHint()));
    }

    @Test
    void invalidMovesDoNotChangeGameState() {
        assertThrows(InvalidWordException.class, () -> game.makeMove(null));
        assertThrows(InvalidWordException.class, () -> game.makeMove(""));
        assertThrows(InvalidWordException.class, () -> game.makeMove("hello"));
        assertThrows(InvalidWordException.class, () -> game.makeMove("кот"));
        assertThrows(InvalidWordException.class, () -> game.makeMove("маска!"));
        assertThrows(WordNotFoundInDictionary.class, () -> game.makeMove("кошка"));

        assertEquals(6, game.getSteps());
        assertTrue(game.getHistory().isEmpty());
        assertFalse(game.isFinished());
    }

    @Test
    void normalizedCorrectGuessWinsImmediately() throws Exception {
        WordleGame gameWithYo = new WordleGame(dictionary, "ершик", log);

        assertEquals("+++++", gameWithYo.makeMove(" ЁРШИК "));
        assertTrue(gameWithYo.isWon());
        assertTrue(gameWithYo.isFinished());
        assertEquals(5, gameWithYo.getSteps());
        assertThrows(IllegalStateException.class, () -> gameWithYo.makeMove("ершик"));
        assertThrows(IllegalStateException.class, gameWithYo::getHint);
    }

    @Test
    void hintsRespectAllPreviousGuessesAndDuplicateLetters() throws Exception {
        assertEquals("^++-+", game.makeMove("касса"));
        assertTrue(Set.of("маска", "ласка").contains(game.getHint()));

        assertEquals("+++--", game.makeMove("масло"));
        assertEquals("маска", game.getHint());
        assertEquals(List.of(
                new WordleGame.Move("касса", "^++-+"),
                new WordleGame.Move("масло", "+++--")), game.getHistory());
        assertEquals(4, game.getSteps());
    }

    @Test
    void automaticMovesNeverRepeatAndRemainConsistent() throws Exception {
        Set<String> used = new HashSet<>();

        while (!game.isFinished()) {
            String hint = game.getHint();
            assertTrue(dictionary.contains(hint));
            assertTrue(used.add(hint));
            for (WordleGame.Move previous : game.getHistory()) {
                assertEquals(previous.feedback(), WordleDictionary.compareWords(previous.word(), hint));
            }
            game.makeMove(hint);
        }

        assertTrue(game.isWon());
        assertEquals(6 - used.size(), game.getSteps());
    }

    @Test
    void losesAfterSixValidIncorrectMoves() throws Exception {
        for (int i = 0; i < WordleGame.MAX_STEPS; i++) {
            game.makeMove("герой");
        }

        assertEquals(0, game.getSteps());
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        assertEquals(6, game.getHistory().size());
        assertThrows(IllegalStateException.class, () -> game.makeMove("маска"));
        assertThrows(IllegalStateException.class, game::getHint);
    }

    @Test
    void correctGuessOnLastAttemptStillWins() throws Exception {
        for (int i = 0; i < WordleGame.MAX_STEPS - 1; i++) {
            game.makeMove("герой");
        }

        assertFalse(game.isFinished());
        assertEquals("+++++", game.makeMove("маска"));
        assertEquals(0, game.getSteps());
        assertTrue(game.isFinished());
        assertTrue(game.isWon());
    }
}
