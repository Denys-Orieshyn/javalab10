package model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;

// Serializable — маркерний інтерфейс: дозволяє зберігати об'єкти Book в потік байтів
// (серіалізація за замовчуванням через ObjectOutputStream / ObjectInputStream).
public final class Book implements Serializable {
    // Версія класу для серіалізації. Зафіксована явно, щоб файл, збережений раніше,
    // читався і після дрібних змін класу (інакше — InvalidClassException).
    @Serial
    private static final long serialVersionUID = 1L;

    private final String title;
    private final String author;
    private final String publisher;
    private final int year;
    private final int pages;
    private final double price;

    public Book(String title, String author, String publisher, int year, int pages, double price) {
        this.title = title;
        this.author = author;
        this.publisher = publisher;
        this.year = year;
        this.pages = pages;
        this.price = price;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getYear() {
        return year;
    }

    public int getPages() {
        return pages;
    }

    public double getPrice() {
        return price;
    }

    @Override
    public String toString() {
        return String.format(Locale.US,
                "%-28s | %-22s | %-15s | %4d | %4d стор. | %6.2f грн",
                title, author, publisher, year, pages, price);
    }
}
