package ru.yandex.practicum;

public class InvalidWordException extends Exception {

    private static final long serialVersionUID = 1L;

    public InvalidWordException() {
        super("Введите слово из пяти русских букв.");
    }
}
