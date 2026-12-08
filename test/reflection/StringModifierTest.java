package reflection;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

// Тести потребують VM-опції --add-opens java.base/java.lang=ALL-UNNAMED
// (вона прописана в конфігурації запуску "Усі тести"); без неї тести пропускаються.
class StringModifierTest {

    @BeforeEach
    void requireOpenedPackage() {
        assumeTrue(StringModifier.isAccessible(), "Запустіть тести з --add-opens java.base/java.lang=ALL-UNNAMED");
    }

    // Літерал змінюється "на місці": це той самий об'єкт, і всі посилання бачать нове значення.
    @Test
    @DisplayName("Літерал: змінюється сам об'єкт, усі посилання бачать нове значення")
    void literalChanged() throws ReflectiveOperationException {
        String literal = "literal-for-test-1";
        String sameReference = literal;

        StringModifier.replace(literal, "змінено");

        assertEquals("змінено", literal);
        assertSame(literal, sameReference);
        assertEquals("змінено", sameReference);
    }

    // Однакові літерали — один об'єкт з пулу рядків, тому зміна видна і в іншому місці коду.
    @Test
    @DisplayName("Пул рядків: інший такий самий літерал теж змінився")
    void stringPool() throws ReflectiveOperationException {
        String first = "literal-for-test-2";

        StringModifier.replace(first, "new value");

        assertEquals("new value", "literal-for-test-2");
    }

    // Рядок, прочитаний з "клавіатури" (Scanner), — окремий об'єкт, не з пулу.
    @Test
    @DisplayName("Рядок, введений з клавіатури (Scanner)")
    void keyboardString() throws ReflectiveOperationException {
        String typed = new Scanner("введений текст\n").nextLine();

        StringModifier.replace(typed, "нове значення");

        assertEquals("нове значення", typed);
        assertEquals(13, typed.length());
    }

    // Довжина може змінюватись в обидва боки, бо замінюється весь масив байтів.
    @Test
    @DisplayName("Заміна на коротший і довший рядок")
    void lengthChanges() throws ReflectiveOperationException {
        String text = new String("abcdef");

        StringModifier.replace(text, "xy");
        assertEquals("xy", text);

        StringModifier.replace(text, "дуже довгий рядок");
        assertEquals("дуже довгий рядок", text);
    }

    // Кодування (coder) копіюється: латиниця -> кирилиця (UTF16) і назад (LATIN1).
    @Test
    @DisplayName("Зміна кодування LATIN1 <-> UTF16")
    void coderChanges() throws ReflectiveOperationException {
        String text = new String("latin");

        StringModifier.replace(text, "кирилиця");
        assertEquals("кирилиця", text);
        assertEquals('к', text.charAt(0));

        StringModifier.replace(text, "latin again");
        assertEquals("latin again", text);
    }

    // Кешований hashCode скидається, тому рядок коректно працює як ключ HashMap / HashSet.
    @Test
    @DisplayName("hashCode перераховується після зміни")
    void hashCodeRecomputed() throws ReflectiveOperationException {
        String text = new String("hash test");
        int oldHash = text.hashCode();          // хеш закешовано в полі hash

        StringModifier.replace(text, "other");

        assertNotEquals(oldHash, text.hashCode());
        assertEquals("other".hashCode(), text.hashCode());
    }

    // Нове значення копіюється: зміна цільового рядка не зачіпає джерело.
    @Test
    @DisplayName("Джерело заміни не змінюється")
    void sourceUntouched() throws ReflectiveOperationException {
        String target = new String("target");
        String source = new String("source");

        StringModifier.replace(target, source);
        StringModifier.replace(target, "again");

        assertEquals("source", source);
    }

    @Test
    @DisplayName("null -> NullPointerException")
    void nullArguments() {
        assertThrows(NullPointerException.class, () -> StringModifier.replace(null, "a"));
        assertThrows(NullPointerException.class, () -> StringModifier.replace(new String("a"), null));
    }
}
