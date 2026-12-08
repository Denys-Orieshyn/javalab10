package reflection;

import java.lang.reflect.Field;
import java.util.Objects;

/**
 * Зміна вмісту "незмінного" рядка через рефлексію.
 *
 * Завдання описує поле char[] value — так було до Java 8. З Java 9 (JEP 254, Compact Strings)
 * рядок зберігає символи в полі byte[] value, а поле byte coder вказує кодування:
 * 0 — LATIN1 (1 байт на символ), 1 — UTF16 (2 байти на символ, напр. для кирилиці).
 * Тому для заміни потрібно змінити обидва поля і скинути кешований хеш-код.
 *
 * З Java 9 пакет java.lang модуля java.base закритий для рефлексії, тому програму треба
 * запускати з опцією JVM: --add-opens java.base/java.lang=ALL-UNNAMED
 */
public final class StringModifier {

    private StringModifier() {
    }

    // Чи відкрито пакет java.lang для нашого коду (тобто чи передано --add-opens)
    public static boolean isAccessible() {
        return String.class.getModule().isOpen("java.lang", StringModifier.class.getModule());
    }

    // Опис закритого поля value, отриманий через рефлексію (для демонстрації)
    public static String describeValueField() throws NoSuchFieldException {
        Field value = String.class.getDeclaredField("value");
        return value.toGenericString();
    }

    /**
     * Замінює вміст об'єкта target на вміст newValue. Змінюється сам об'єкт,
     * тому зміну побачать усі змінні, що посилаються на нього.
     *
     * @throws java.lang.reflect.InaccessibleObjectException якщо не передано --add-opens
     */
    public static void replace(String target, String newValue) throws ReflectiveOperationException {
        Objects.requireNonNull(target, "target");
        Objects.requireNonNull(newValue, "newValue");

        Field value = String.class.getDeclaredField("value");          // private final byte[] value
        Field coder = String.class.getDeclaredField("coder");          // private final byte coder
        Field hash = String.class.getDeclaredField("hash");            // кешований hashCode
        Field hashIsZero = String.class.getDeclaredField("hashIsZero");
        for (Field field : new Field[]{value, coder, hash, hashIsZero}) {
            field.setAccessible(true);     // знімаємо перевірку доступу private (і final для set)
        }

        byte[] bytes = ((byte[]) value.get(newValue)).clone();          // копія, а не спільний масив
        value.set(target, bytes);
        coder.setByte(target, coder.getByte(newValue));
        // hashCode рядка кешується при першому виклику — скидаємо, щоб він перерахувався
        hash.setInt(target, 0);
        hashIsZero.setBoolean(target, false);
    }
}
