package i18n;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.text.MessageFormat;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MessagesTest {

    private static Set<String> keys(Locale locale) {
        return ResourceBundle.getBundle(Messages.BUNDLE, locale,
                ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES)).keySet();
    }

    // У кожному файлі мови є всі ключі базового файлу — жоден текст не "зникне" після зміни мови.
    @ParameterizedTest(name = "мова {0}")
    @ValueSource(strings = {"en", "de"})
    @DisplayName("Файли мов містять однаковий набір ключів")
    void sameKeys(String language) {
        assertEquals(keys(Messages.UKRAINIAN), keys(Locale.of(language)));
    }

    // Після setLocale тексти беруться з іншого файлу ресурсів.
    @Test
    @DisplayName("Зміна мови змінює тексти")
    void switchLanguage() {
        Messages messages = new Messages(Messages.UKRAINIAN);
        assertEquals("Вибір мови", messages.get("menu.8"));

        messages.setLocale(Locale.ENGLISH);
        assertEquals("Choose language", messages.get("menu.8"));

        messages.setLocale(Locale.GERMAN);
        assertEquals("Sprache wählen", messages.get("menu.8"));
    }

    // Параметри підставляються, а числа форматуються за правилами мови (кома або крапка).
    @Test
    @DisplayName("Ціна форматується за правилами мови")
    void numberFormat() {
        Messages messages = new Messages(Messages.UKRAINIAN);
        assertEquals("450,50 грн", messages.format("book.price", 450.5));

        messages.setLocale(Locale.ENGLISH);
        assertEquals("450.50 UAH", messages.format("book.price", 450.5));

        messages.setLocale(Locale.GERMAN);
        assertEquals("450,50 UAH", messages.format("book.price", 450.5));
    }

    // Для мови без файлу (французька) береться базовий файл, а не мова операційної системи.
    @Test
    @DisplayName("Непідтримувана мова -> базовий (український) файл")
    void unsupportedLanguageFallsBackToBase() {
        assertEquals("Вибір мови", new Messages(Locale.FRENCH).get("menu.8"));
    }

    // Назви мов у меню вибору — кожна своєю мовою.
    @Test
    @DisplayName("Назви мов: Українська, English, Deutsch")
    void languageNames() {
        assertEquals("Українська", Messages.languageName(Messages.UKRAINIAN));
        assertEquals("English", Messages.languageName(Locale.ENGLISH));
        assertEquals("Deutsch", Messages.languageName(Locale.GERMAN));
    }

    // Кожен шаблон з параметрами коректний для MessageFormat (немає незакритих {, зайвих апострофів).
    @ParameterizedTest(name = "мова {0}")
    @ValueSource(strings = {"uk", "en", "de"})
    @DisplayName("Усі шаблони з параметрами форматуються без помилок")
    void allPatternsValid(String language) {
        Locale locale = Locale.of(language);
        Messages messages = new Messages(locale);
        for (String key : keys(locale)) {
            String pattern = messages.get(key);
            if (pattern.contains("{")) {
                String result = new MessageFormat(pattern, locale).format(new Object[]{1, 2});
                assertFalse(result.contains("{"), key + " -> " + result);
            }
        }
    }
}
