package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class WordleDictionaryLoaderTest {

    @TempDir
    Path tempDir;

    private WordleDictionaryLoader loader;

    @BeforeEach
    void setUp() {
        loader = new WordleDictionaryLoader(new PrintWriter(System.out, true));
    }

    @Test
    void loadsUtf8FileAndFiltersItsEntireContents() throws IOException, DictionaryException {
        Path file = tempDir.resolve("words.txt");
        Files.writeString(file, "кот\nЁРШИК\nкошка\nавтомобиль\nгерой\n", StandardCharsets.UTF_8);

        WordleDictionary dictionary = loader.load(file.toString());

        assertEquals(List.of("ершик", "кошка", "герой"), dictionary.getWords());
    }

    @Test
    void rejectsFileWithoutValidWords() throws IOException {
        Path file = tempDir.resolve("empty.txt");
        Files.writeString(file, "кот\nhello\n", StandardCharsets.UTF_8);

        assertThrows(DictionaryException.class, () -> loader.load(file.toString()));

        Files.writeString(file, "", StandardCharsets.UTF_8);
        assertThrows(DictionaryException.class, () -> loader.load(file.toString()));
    }

    @Test
    void reportsMissingDictionary() {
        DictionaryException exception = assertThrows(DictionaryException.class,
                () -> loader.load(tempDir.resolve("missing.txt").toString()));

        assertTrue(exception.getCause() instanceof IOException);
    }
}
