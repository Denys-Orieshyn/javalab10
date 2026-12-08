package view;

import i18n.Messages;
import model.Book;

import java.util.List;
import java.util.Locale;

public class BookView {
    private static final String SEPARATOR = "-".repeat(110);
    private static final String ROW = "%-28s | %-22s | %-15s | %4s | %10s | %10s%n";

    private final Messages messages;

    public BookView(Messages messages) {
        this.messages = messages;
    }

    public void printMenu() {
        System.out.println("\n================= " + messages.get("menu.title") + " =================");
        for (int i = 1; i <= 8; i++) {
            System.out.println(i + ". " + messages.get("menu." + i));
        }
        System.out.println("0. " + messages.get("menu.0"));
    }

    public void printBooks(String header, Book[] books) {
        System.out.println("\n=== " + header + " ===");
        if (books == null || books.length == 0) {
            System.out.println(messages.get("books.notFound"));
            return;
        }

        System.out.println(SEPARATOR);
        System.out.printf(ROW, messages.get("table.title"), messages.get("table.author"),
                messages.get("table.publisher"), messages.get("table.year"),
                messages.get("table.pages"), messages.get("table.price"));
        System.out.println(SEPARATOR);
        for (Book book : books) {
            System.out.print(formatBook(book));
        }
        System.out.println(SEPARATOR);
    }

    // Рядок таблиці: одиниці виміру і формат числа (кома чи крапка) залежать від мови
    public String formatBook(Book book) {
        return String.format(ROW, book.getTitle(), book.getAuthor(), book.getPublisher(), book.getYear(),
                messages.format("book.pages", book.getPages()),
                messages.format("book.price", book.getPrice()));
    }

    public void printLanguages(List<Locale> locales) {
        System.out.println("\n=== " + messages.get("language.title") + " ===");
        for (int i = 0; i < locales.size(); i++) {
            System.out.println((i + 1) + ". " + Messages.languageName(locales.get(i)));
        }
    }

    public void printMessage(String message) {
        System.out.println(message);
    }
}
