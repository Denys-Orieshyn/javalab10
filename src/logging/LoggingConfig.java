package logging;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.LogManager;

/**
 * Налаштування java.util.logging з файлу resources/logging.properties:
 * - FINEST/FINER не проходять рівень реєстраторів (FINE);
 * - FINE та INFO записуються лише у файл logs/books.log;
 * - WARNING та SEVERE — і у файл, і в консоль.
 */
public final class LoggingConfig {
    public static final Path LOG_DIR = Path.of("logs");
    public static final Path LOG_FILE = LOG_DIR.resolve("books.log");

    private LoggingConfig() {
    }

    public static void init() {
        try {
            // FileHandler не створює папки сам — без цього буде NoSuchFileException
            Files.createDirectories(LOG_DIR);
            try (InputStream config = LoggingConfig.class.getResourceAsStream("/logging.properties")) {
                if (config == null) {
                    System.err.println("Не знайдено logging.properties, використовуються налаштування за замовчуванням");
                    return;
                }
                LogManager.getLogManager().readConfiguration(config);
            }
        } catch (IOException e) {
            System.err.println("Не вдалося налаштувати логування: " + e.getMessage());
        }
    }
}
