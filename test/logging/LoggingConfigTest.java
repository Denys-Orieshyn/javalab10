package logging;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.UUID;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.*;

class LoggingConfigTest {

    @BeforeAll
    static void init() {
        LoggingConfig.init();
    }

    private static <T extends Handler> T handler(Class<T> type) {
        for (Handler handler : Logger.getLogger("").getHandlers()) {
            if (type.isInstance(handler)) {
                return type.cast(handler);
            }
        }
        return fail("Не знайдено обробник " + type.getSimpleName());
    }

    // Рівень реєстратора — перший фільтр: FINEST/FINER відкидаються, FINE і вище проходять.
    @Test
    @DisplayName("Реєстратор пакета: FINE проходить, FINEST відкидається")
    void loggerLevel() {
        Logger logger = Logger.getLogger("controller.BookController");

        assertTrue(logger.isLoggable(Level.FINE));
        assertFalse(logger.isLoggable(Level.FINER));
        assertFalse(logger.isLoggable(Level.FINEST));
    }

    // Рівень обробника — другий фільтр: у консоль лише WARNING і SEVERE.
    @Test
    @DisplayName("Консоль: лише WARNING і SEVERE")
    void consoleLevel() {
        ConsoleHandler console = handler(ConsoleHandler.class);

        assertFalse(console.isLoggable(new LogRecord(Level.FINE, "x")));
        assertFalse(console.isLoggable(new LogRecord(Level.INFO, "x")));
        assertTrue(console.isLoggable(new LogRecord(Level.WARNING, "x")));
        assertTrue(console.isLoggable(new LogRecord(Level.SEVERE, "x")));
    }

    // У файл потрапляє все від FINE.
    @Test
    @DisplayName("Файл: усе від FINE")
    void fileLevel() {
        FileHandler file = handler(FileHandler.class);

        assertFalse(file.isLoggable(new LogRecord(Level.FINEST, "x")));
        assertTrue(file.isLoggable(new LogRecord(Level.FINE, "x")));
        assertTrue(file.isLoggable(new LogRecord(Level.INFO, "x")));
    }

    // Повідомлення реально записуються у файл logs/books.log, а FINEST — ні.
    @Test
    @DisplayName("Запис у logs/books.log: FINE і SEVERE є, FINEST немає")
    void writesToFile() throws IOException {
        Logger logger = Logger.getLogger("model.LoggingTest");
        String id = UUID.randomUUID().toString();

        logger.finest("finest " + id);
        logger.fine("fine " + id);
        logger.severe("severe " + id);
        handler(FileHandler.class).flush();

        String log = Files.readString(LoggingConfig.LOG_FILE, StandardCharsets.UTF_8);
        assertTrue(log.contains("fine " + id));
        assertTrue(log.contains("severe " + id));
        assertFalse(log.contains("finest " + id));
    }
}
