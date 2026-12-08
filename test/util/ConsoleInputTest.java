package util;

import i18n.Messages;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleInputTest {

    // Створює ConsoleInput, який "читає з клавіатури" заданий текст
    private static ConsoleInput inputOf(String text) {
        return new ConsoleInput(new Scanner(text), new Messages(Messages.UKRAINIAN));
    }

    // Некоректне число перехоплюється в try-catch, програма просить ввести ще раз і бере перше коректне.
    @Test
    @DisplayName("readInt пропускає некоректне введення")
    void readIntRetries() {
        assertEquals(2020, inputOf("абв\n12.5\n2020\n").readInt(">"));
    }

    // Пробіли навколо числа ігноруються.
    @Test
    @DisplayName("readInt обрізає пробіли")
    void readIntTrims() {
        assertEquals(-5, inputOf("  -5  \n").readInt(">"));
    }

    // Порожні рядки пропускаються, поки не буде введено значення.
    @Test
    @DisplayName("readNonEmpty пропускає порожні рядки")
    void readNonEmptyRetries() {
        assertEquals("Фоліо", inputOf("\n   \nФоліо\n").readNonEmpty(">"));
    }

    // Якщо введення закінчилось — NoSuchElementException (його ловить Main).
    @Test
    @DisplayName("Кінець введення -> NoSuchElementException")
    void endOfInput() {
        assertThrows(NoSuchElementException.class, () -> inputOf("").readLine(">"));
        assertFalse(inputOf("").hasNextLine());
    }
}
