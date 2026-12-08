package reflection;

import java.lang.reflect.InaccessibleObjectException;
import java.util.Scanner;

/**
 * Завдання 10.1: зміна значення рядка через рефлексію.
 * Запуск: VM options = --add-opens java.base/java.lang=ALL-UNNAMED
 */
public class ReflectionDemo {
    private static final String PROGRAM_VALUE = "Значення, задане програмно";

    public static void main(String[] args) throws ReflectiveOperationException {
        System.out.println("=== 10.1. Зміна рядка через рефлексію ===");
        System.out.println("Поле класу String: " + StringModifier.describeValueField());
        if (!StringModifier.isAccessible()) {
            System.out.println("Пакет java.lang закритий для рефлексії. Запустіть програму з опцією JVM:");
            System.out.println("  --add-opens java.base/java.lang=ALL-UNNAMED");
            return;
        }
        Scanner scanner = new Scanner(System.in);
        try {
            literalString();
            keyboardString(scanner);
        } catch (InaccessibleObjectException e) {
            System.out.println("Доступ до поля заборонено: " + e.getMessage());
        }
    }

    // Спосіб 1: рядок створено як літерал, нове значення задано програмно
    private static void literalString() throws ReflectiveOperationException {
        System.out.println("\n--- 1. Рядок-літерал, значення для заміни задано програмно ---");
        String literal = "Hello, World!";
        String sameObject = literal;
        int identity = System.identityHashCode(literal);

        System.out.println("До зміни:    " + literal + " (довжина " + literal.length() + ")");
        StringModifier.replace(literal, PROGRAM_VALUE);
        System.out.println("Після зміни: " + literal + " (довжина " + literal.length() + ")");

        System.out.println("Той самий об'єкт у пам'яті: " + (identity == System.identityHashCode(literal)));
        System.out.println("Інша змінна з тим самим посиланням: " + sameObject);
        // Літерали з однаковим текстом — це один об'єкт з пулу рядків (string pool),
        // тому зміна торкнулась і цього літерала в іншому місці коду
        String anotherLiteral = "Hello, World!";
        System.out.println("Новий літерал \"Hello, World!\" у коді: " + anotherLiteral);
    }

    // Спосіб 2: рядок введено з клавіатури, нове значення теж вводиться (або береться програмне)
    private static void keyboardString(Scanner scanner) throws ReflectiveOperationException {
        System.out.println("\n--- 2. Рядок, введений з клавіатури ---");
        System.out.print("Введіть рядок: ");
        String typed = scanner.nextLine();
        System.out.print("Введіть нове значення (Enter — \"" + PROGRAM_VALUE + "\"): ");
        String replacement = scanner.nextLine();
        if (replacement.isEmpty()) {
            replacement = PROGRAM_VALUE;
        }

        System.out.println("До зміни:    " + typed + " (довжина " + typed.length() + ")");
        StringModifier.replace(typed, replacement);
        System.out.println("Після зміни: " + typed + " (довжина " + typed.length() + ")");
        System.out.println("equals(нове значення): " + typed.equals(replacement)
                + ", hashCode збігається: " + (typed.hashCode() == replacement.hashCode()));
    }
}
