import controller.BookController;
import i18n.Messages;
import logging.LoggingConfig;
import model.BookModel;
import storage.BookFileManager;
import util.ConsoleInput;
import view.BookView;

import java.util.NoSuchElementException;
import java.util.logging.Logger;

/**
 * Завдання 10.2–10.3: програма "Книги" із завдання 5.2 (збереження і читання набору книг
 * через серіалізацію) з доданими логуванням і вибором мови інтерфейсу.
 */
public class Main {
    private static final Logger log = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        LoggingConfig.init();
        log.info("Програму запущено");

        Messages messages = new Messages(Messages.UKRAINIAN);
        ConsoleInput input = new ConsoleInput(messages);
        BookController controller = new BookController(
                new BookModel(), new BookView(messages), new BookFileManager(), input, messages);
        try {
            controller.run();
        } catch (NoSuchElementException e) {
            // Введення закінчилось (Ctrl+D / Ctrl+Z) — завершуємо програму
            log.warning("Введення закінчилось несподівано");
            System.out.println("\n" + messages.get("app.inputEnded"));
        }
        System.out.println(messages.get("app.finished"));
        log.info("Програму завершено");
    }
}
