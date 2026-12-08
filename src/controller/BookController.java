package controller;

import i18n.Messages;
import model.Book;
import model.BookModel;
import storage.BookFileManager;
import util.ConsoleInput;
import view.BookView;

import java.io.IOException;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

public class BookController {
    private static final Logger log = Logger.getLogger(BookController.class.getName());
    private static final String DEFAULT_FILE = "data/books.dat";

    private final BookModel model;
    private final BookView view;
    private final BookFileManager fileManager;
    private final ConsoleInput input;
    private final Messages messages;

    public BookController(BookModel model, BookView view, BookFileManager fileManager,
                          ConsoleInput input, Messages messages) {
        this.model = model;
        this.view = view;
        this.fileManager = fileManager;
        this.input = input;
        this.messages = messages;
    }

    public void run() {
        log.info("Відкрито меню книг");
        view.printBooks(messages.get("books.initial"), model.getAllBooks());

        boolean isRunning = true;
        while (isRunning) {
            view.printMenu();
            if (!input.hasNextLine()) {
                break;
            }
            String choice = input.readLine(messages.get("menu.choose"));
            log.fine(() -> "Обрано пункт меню: " + choice);

            switch (choice) {
                case "1" -> handleSearchByAuthor();
                case "2" -> handleSearchByPublisher();
                case "3" -> handleSearchAfterYear();
                case "4" -> view.printBooks(messages.get("books.sorted"), model.getSortedByPublisher());
                case "5" -> view.printBooks(messages.get("books.current"), model.getAllBooks());
                case "6" -> handleSave();
                case "7" -> handleLoad();
                case "8" -> handleLanguage();
                case "0" -> isRunning = false;
                default -> {
                    log.warning("Некоректний пункт меню: \"" + choice + "\"");
                    view.printMessage(messages.format("menu.invalid", 0, 8));
                }
            }
        }
        log.info("Роботу з меню книг завершено");
    }

    private void handleSearchByAuthor() {
        String author = input.readNonEmpty(messages.get("prompt.author"));
        view.printBooks(messages.format("books.byAuthor", author), model.findByAuthor(author));
    }

    private void handleSearchByPublisher() {
        String publisher = input.readNonEmpty(messages.get("prompt.publisher"));
        view.printBooks(messages.format("books.byPublisher", publisher), model.findByPublisher(publisher));
    }

    private void handleSearchAfterYear() {
        int year = input.readInt(messages.get("prompt.year"));
        // рік передаємо рядком, інакше MessageFormat відформатує його як число з розділювачем: "2 020"
        view.printBooks(messages.format("books.afterYear", String.valueOf(year)),
                model.findPublishedAfterYear(year));
    }

    private String askFilePath() {
        String path = input.readLine(messages.format("prompt.file", DEFAULT_FILE));
        return path.isEmpty() ? DEFAULT_FILE : path;
    }

    private void handleSave() {
        String path = askFilePath();
        log.info("Збереження набору книг у файл " + path);
        try {
            fileManager.save(model.getAllBooks(), path);
            view.printMessage(messages.format("file.saved", path));
        } catch (IOException e) {
            log.log(Level.SEVERE, "Не вдалося зберегти книги у файл " + path, e);
            view.printMessage(messages.format("file.saveError", e.getMessage()));
        }
    }

    private void handleLoad() {
        String path = askFilePath();
        log.info("Читання набору книг з файлу " + path);
        try {
            Book[] loaded = fileManager.load(path);
            model.setBooks(loaded);
            view.printBooks(messages.format("books.loaded", path), model.getAllBooks());
        } catch (IOException e) {
            log.log(Level.SEVERE, "Не вдалося прочитати книги з файлу " + path, e);
            view.printMessage(messages.format("file.loadError", e.getMessage()));
        } catch (ClassNotFoundException e) {
            log.log(Level.SEVERE, "Файл " + path + " містить невідомий клас", e);
            view.printMessage(messages.format("file.classError", e.getMessage()));
        }
    }

    // Пункт "Вибір мови": після зміни всі тексти інтерфейсу беруться з іншого файлу ресурсів
    private void handleLanguage() {
        view.printLanguages(Messages.SUPPORTED);
        String choice = input.readLine(messages.get("language.choose"));
        try {
            Locale locale = Messages.SUPPORTED.get(Integer.parseInt(choice) - 1);
            messages.setLocale(locale);
            log.info("Мову інтерфейсу змінено на " + locale);
            view.printMessage(messages.format("language.changed", messages.get("language.name")));
        } catch (NumberFormatException | IndexOutOfBoundsException e) {
            log.warning("Некоректний вибір мови: \"" + choice + "\"");
            view.printMessage(messages.get("language.invalid"));
        }
    }
}
