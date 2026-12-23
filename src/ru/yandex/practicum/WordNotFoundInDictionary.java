package ru.yandex.practicum;

public class WordNotFoundInDictionary extends Exception {

    private static final long serialVersionUID = 1L;

    public WordNotFoundInDictionary(String word) {
        super("Слово «" + word + "» отсутствует в словаре.");
    }
}
