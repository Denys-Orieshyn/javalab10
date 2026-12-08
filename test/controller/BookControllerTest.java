package controller;

import i18n.Messages;
import model.BookModel;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import storage.BookFileManager;
import util.ConsoleInput;
import view.BookView;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class BookControllerTest {

    @TempDir
    Path tempDir;

    private final Logger logger = Logger.getLogger(BookController.class.getName());
    private final List<LogRecord> records = new ArrayList<>();
    private final Handler collector = new Handler() {
        @Override
        public void publish(LogRecord record) {
            records.add(record);
        }

        @Override
        public void flush() {
        }

        @Override
        public void close() {
        }
    };
    private final PrintStream originalOut = System.out;
    private final ByteArrayOutputStream output = new ByteArrayOutputStream();
    private Level originalLevel;

    @BeforeEach
    void setUp() {
        originalLevel = logger.getLevel();
        logger.setLevel(Level.ALL);
        logger.addHandler(collector);
        System.setOut(new PrintStream(output, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown() {
        System.setOut(originalOut);
        logger.removeHandler(collector);
        logger.setLevel(originalLevel);
    }

    // Запускає меню з "клавіатурним" введенням і повертає все, що програма вивела
    private String run(String keyboard, Messages messages) {
        ConsoleInput input = new ConsoleInput(new Scanner(keyboard), messages);
        new BookController(new BookModel(), new BookView(messages), new BookFileManager(), input, messages).run();
        return output.toString(StandardCharsets.UTF_8);
    }

    private boolean logged(Level level) {
        return records.stream().anyMatch(r -> r.getLevel() == level);
    }

    // Пункт 8 -> 2 перемикає інтерфейс на англійську: меню і таблиця виводяться англійською.
    @Test
    @DisplayName("Вибір мови: після пункту 8 -> 2 інтерфейс англійською")
    void switchToEnglish() {
        Messages messages = new Messages(Messages.UKRAINIAN);

        String out = run("8\n2\n5\n0\n", messages);

        assertEquals(Locale.ENGLISH, messages.getLocale());
        assertTrue(out.contains("МЕНЮ: КНИГИ"));
        assertTrue(out.contains("MENU: BOOKS"));
        assertTrue(out.contains("Current set of books"));
        assertTrue(out.contains("450.00 UAH"));
    }

    // Некоректний пункт меню — попередження в лог (WARNING) і повідомлення користувачу.
    @Test
    @DisplayName("Некоректний пункт меню -> WARNING")
    void invalidChoiceLogsWarning() {
        String out = run("9\n0\n", new Messages(Messages.UKRAINIAN));

        assertTrue(logged(Level.WARNING));
        assertTrue(out.contains("Некоректний вибір. Введіть цифру від 0 до 8."));
    }

    // Помилка запису файлу (шлях — це папка) — SEVERE з винятком у лог.
    @Test
    @DisplayName("Помилка збереження файлу -> SEVERE з винятком")
    void saveErrorLogsSevere() {
        run("6\n" + tempDir + "\n0\n", new Messages(Messages.UKRAINIAN));

        LogRecord severe = records.stream().filter(r -> r.getLevel() == Level.SEVERE).findFirst().orElseThrow();
        assertNotNull(severe.getThrown());
    }

    // Успішне збереження — лише INFO, без попереджень і помилок.
    @Test
    @DisplayName("Успішне збереження -> INFO, без WARNING/SEVERE")
    void saveSuccessLogsInfo() {
        String file = tempDir.resolve("books.dat").toString();

        String out = run("6\n" + file + "\n0\n", new Messages(Messages.UKRAINIAN));

        assertTrue(out.contains("Набір книг збережено у файл"));
        assertTrue(logged(Level.INFO));
        assertFalse(logged(Level.WARNING));
        assertFalse(logged(Level.SEVERE));
    }
}
