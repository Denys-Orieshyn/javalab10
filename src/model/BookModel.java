package model;

import java.util.Arrays;
import java.util.logging.Logger;

public class BookModel {
    private static final Logger log = Logger.getLogger(BookModel.class.getName());

    // Заздалегідь підготовлені дані для ініціалізації об'єктів
    private static final String[] TITLES = {
            "Кобзар", "Тіні забутих предків", "Тигролови", "Захар Беркут",
            "Лісова пісня", "Енеїда", "Кайдашева сім'я", "Сад Гетсиманський",
            "Чистий код", "Ефективна Java", "Патерни проєктування", "Чиста архітектура"
    };

    private static final String[] AUTHORS = {
            "Тарас Шевченко", "Михайло Коцюбинський", "Іван Багряний", "Іван Франко",
            "Леся Українка", "Іван Котляревський", "Іван Нечуй-Левицький", "Іван Багряний",
            "Роберт Мартін", "Джошуа Блох", "Ерік Фрімен", "Роберт Мартін"
    };

    private static final String[] PUBLISHERS = {
            "Абабагаламага", "Фоліо", "КСД", "Віват",
            "Абабагаламага", "Фоліо", "Ранок", "КСД",
            "Фабула", "Основи", "Фабула", "Віват"
    };

    private static final int[] YEARS = {
            2015, 2018, 2020, 2012, 2019, 2016, 2014, 2021, 2019, 2022, 2020, 2023
    };

    private static final int[] PAGES = {
            720, 240, 320, 280, 190, 350, 210, 560, 464, 416, 672, 512
    };

    private static final double[] PRICES = {
            450.0, 220.5, 310.0, 260.0, 240.0, 290.0, 185.0, 380.0, 650.0, 790.0, 820.0, 710.0
    };

    private Book[] books;

    public BookModel() {
        this.books = createInitialBooks();
        log.fine(() -> "Створено модель з " + books.length + " книг");
    }

    // Ініціалізація масиву з 12 книг за порядком проходження підготовлених даних
    private Book[] createInitialBooks() {
        Book[] result = new Book[TITLES.length];
        for (int i = 0; i < TITLES.length; i++) {
            result[i] = new Book(
                    TITLES[i], AUTHORS[i], PUBLISHERS[i],
                    YEARS[i], PAGES[i], PRICES[i]
            );
            Book created = result[i];
            // FINEST — детальне трасування; рівень реєстратора FINE його відкидає
            log.finest(() -> "Ініціалізовано книгу: " + created.getTitle());
        }
        return result;
    }

    public Book[] getAllBooks() {
        return Arrays.copyOf(books, books.length);
    }

    // Заміна набору книг — використовується після читання з файлу
    public void setBooks(Book[] newBooks) {
        if (newBooks == null) {
            throw new IllegalArgumentException("Набір книг не може бути null");
        }
        this.books = Arrays.copyOf(newBooks, newBooks.length);
        log.fine(() -> "Набір книг замінено, книг: " + newBooks.length);
    }

    // 1. Пошук книг зазначеного автора
    public Book[] findByAuthor(String author) {
        Book[] temp = new Book[books.length];
        int count = 0;
        for (Book book : books) {
            if (book.getAuthor().equalsIgnoreCase(author)) {
                temp[count++] = book;
            }
        }
        logResult("автором \"" + author + "\"", count);
        return Arrays.copyOf(temp, count);
    }

    // 2. Пошук книг, виданих зазначеним видавництвом
    public Book[] findByPublisher(String publisher) {
        Book[] temp = new Book[books.length];
        int count = 0;
        for (Book book : books) {
            if (book.getPublisher().equalsIgnoreCase(publisher)) {
                temp[count++] = book;
            }
        }
        logResult("видавництвом \"" + publisher + "\"", count);
        return Arrays.copyOf(temp, count);
    }

    // 3. Пошук книг, виданих пізніше вказаного року
    public Book[] findPublishedAfterYear(int year) {
        Book[] temp = new Book[books.length];
        int count = 0;
        for (Book book : books) {
            if (book.getYear() > year) {
                temp[count++] = book;
            }
        }
        logResult("роком > " + year, count);
        return Arrays.copyOf(temp, count);
    }

    // 4. Сортування копії масиву за видавництвами через Comparator
    public Book[] getSortedByPublisher() {
        Book[] sorted = Arrays.copyOf(books, books.length);
        Arrays.sort(sorted, new PublisherComparator());
        return sorted;
    }

    private static void logResult(String criterion, int count) {
        log.fine(() -> "Пошук за " + criterion + ": знайдено " + count);
    }
}
