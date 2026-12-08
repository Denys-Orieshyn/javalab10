package util;

import i18n.Messages;

import java.util.Scanner;
import java.util.logging.Logger;

// Введення даних з клавіатури з перевіркою коректності.
// Один Scanner на всю програму: кілька Scanner'ів над System.in заважають один одному.
public class ConsoleInput {
    private static final Logger log = Logger.getLogger(ConsoleInput.class.getName());

    private final Scanner scanner;
    private final Messages messages;

    public ConsoleInput(Messages messages) {
        this(new Scanner(System.in), messages);
    }

    // Конструктор для тестів: можна передати Scanner, що читає з рядка
    public ConsoleInput(Scanner scanner, Messages messages) {
        this.scanner = scanner;
        this.messages = messages;
    }

    // Читає рядок. Якщо введення закінчилось (Ctrl+D / Ctrl+Z), кидає NoSuchElementException.
    public String readLine(String prompt) {
        System.out.print(prompt + " ");
        return scanner.nextLine().trim();
    }

    // Читає непорожній рядок: поки користувач вводить порожній — просить ще раз.
    public String readNonEmpty(String prompt) {
        while (true) {
            String line = readLine(prompt);
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println(messages.get("input.empty"));
        }
    }

    // Читає ціле число. Некоректне введення ловимо в try-catch і просимо ввести ще раз.
    public int readInt(String prompt) {
        while (true) {
            String line = readLine(prompt);
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                log.fine(() -> "Введено не число: \"" + line + "\"");
                System.out.println(messages.format("input.notInt", line));
            }
        }
    }

    // Чи є ще що читати (false, якщо введення закінчилось)
    public boolean hasNextLine() {
        try {
            return scanner.hasNextLine();
        } catch (IllegalStateException e) {
            return false;
        }
    }
}
