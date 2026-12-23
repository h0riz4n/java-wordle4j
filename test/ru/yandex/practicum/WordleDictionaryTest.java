package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.PrintWriter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryTest {

    private PrintWriter log;

    @BeforeEach
    void setUp() {
        log = new PrintWriter(System.out, true);
    }

    @Test
    void normalizesFiltersAndDeduplicatesWords() throws DictionaryException {
        WordleDictionary dictionary = new WordleDictionary(
                List.of(" ЁРШИК ", "ершик", "Герой", "кот", "кошка!", "hello", "", "а-бва"), log);

        assertEquals(List.of("ершик", "герой"), dictionary.getWords());
        assertTrue(dictionary.contains("ЁРШИК"));
        assertTrue(dictionary.contains("ГЕРОЙ"));
        assertFalse(dictionary.contains("кот"));
        assertFalse(dictionary.contains(null));
        assertTrue(dictionary.contains(dictionary.getRandomWord()));
    }

    @Test
    void rejectsEmptyDictionary() {
        assertThrows(DictionaryException.class,
                () -> new WordleDictionary(List.of(), log));
        assertThrows(DictionaryException.class,
                () -> new WordleDictionary(List.of("кот", "hello"), log));
    }

    @Test
    void validatesNormalizedWords() {
        assertTrue(WordleDictionary.isValidWord(WordleDictionary.normalize(" ЁРШИК ")));
        assertFalse(WordleDictionary.isValidWord(""));
        assertFalse(WordleDictionary.isValidWord("кот"));
        assertFalse(WordleDictionary.isValidWord("кошечка"));
        assertFalse(WordleDictionary.isValidWord("к0шка"));
        assertFalse(WordleDictionary.isValidWord("ко-шк"));
        assertFalse(WordleDictionary.isValidWord("hello"));
        assertFalse(WordleDictionary.isValidWord(null));
    }

    @Test
    void comparesWordsUsingAllFeedbackSymbols() {
        assertEquals("+^-^-", WordleDictionary.compareWords("гонец", "герой"));
        assertEquals("+++++", WordleDictionary.compareWords("герой", "герой"));
        assertEquals("-----", WordleDictionary.compareWords("сталь", "герой"));
    }

    @Test
    void countsEachAnswerLetterOnlyOnceAndPrioritizesExactMatches() {
        assertEquals("^++-+", WordleDictionary.compareWords("касса", "маска"));
        assertEquals("-++++", WordleDictionary.compareWords("шашка", "кашка"));
        assertEquals("^^+^^", WordleDictionary.compareWords("сосна", "насос"));
    }
}
