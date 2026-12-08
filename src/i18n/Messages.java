package i18n;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * Тексти інтерфейсу поточною мовою.
 * Файли з перекладами лежать у resources/location: messages.properties (українська, базовий),
 * messages_en.properties, messages_de.properties.
 */
public final class Messages {
    private static final Logger log = Logger.getLogger(Messages.class.getName());

    public static final String BUNDLE = "location.messages";
    public static final Locale UKRAINIAN = Locale.of("uk");
    public static final List<Locale> SUPPORTED = List.of(UKRAINIAN, Locale.ENGLISH, Locale.GERMAN);

    // Без fallback на мову операційної системи: якщо файлу для мови немає,
    // одразу береться базовий messages.properties, а не, наприклад, англійський файл
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private Locale locale;
    private ResourceBundle bundle;

    public Messages(Locale locale) {
        setLocale(locale);
    }

    public void setLocale(Locale locale) {
        this.bundle = ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK);
        this.locale = locale;
        log.fine(() -> "Завантажено ресурси для мови " + locale);
    }

    public Locale getLocale() {
        return locale;
    }

    // Текст без параметрів
    public String get(String key) {
        return bundle.getString(key);
    }

    // Текст з параметрами {0}, {1}...; числа форматуються за правилами поточної мови
    public String format(String key, Object... args) {
        return new MessageFormat(bundle.getString(key), locale).format(args);
    }

    // Назва мови її ж мовою (Українська, English, Deutsch) — для меню вибору мови
    public static String languageName(Locale locale) {
        return ResourceBundle.getBundle(BUNDLE, locale, NO_FALLBACK).getString("language.name");
    }
}
