package ru.yandex.practicum;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {

    private static final String DICTIONARY_FILE = "words_ru.txt";
    private static final String LOG_FILE = "wordle.log";

    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(
                new BufferedWriter(new FileWriter(LOG_FILE, StandardCharsets.UTF_8)), true)) {
            try (Scanner input = new Scanner(System.in, StandardCharsets.UTF_8)) {
                WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
                WordleDictionary dictionary = loader.load(DICTIONARY_FILE);
                WordleGame game = new WordleGame(dictionary, log);

                play(game, input, System.out);
                log.println("Игра завершена. Победа: " + game.isWon()
                        + ", попыток осталось: " + game.getSteps());
            } catch (Exception e) {
                e.printStackTrace(log);
                System.out.println("Не удалось завершить игру. Подробности в файле " + LOG_FILE + ".");
            }

            if (log.checkError()) {
                throw new IOException("Ошибка записи журнала игры.");
            }
        } catch (IOException e) {
            System.out.println("Не удалось открыть или записать журнал игры.");
        }
    }

    static void play(WordleGame game, Scanner input, PrintStream output) {
        output.println("Угадайте слово из пяти букв за шесть попыток.");
        output.println("Нажмите Enter, чтобы сделать ход с подсказкой компьютера.");
        output.println("+ — буква на своём месте, ^ — на другом месте, - — нет совпадения.");

        while (!game.isFinished()) {
            output.println("Осталось попыток: " + game.getSteps());
            output.print("> ");
            if (!input.hasNextLine()) {
                output.println("Ввод завершён.");
                break;
            }

            String word = WordleDictionary.normalize(input.nextLine());
            if (word.isEmpty()) {
                word = game.getHint();
                output.println("Подсказка: " + word);
            }

            try {
                String feedback = game.makeMove(word);
                output.println(word);
                output.println(feedback);
            } catch (InvalidWordException | WordNotFoundInDictionary e) {
                output.println(e.getMessage());
            }
        }

        if (game.isWon()) {
            output.println("Вы угадали слово!");
        } else if (game.isFinished()) {
            output.println("Попытки закончились.");
        }
        output.println("Загаданное слово: " + game.getAnswer());
    }

}
