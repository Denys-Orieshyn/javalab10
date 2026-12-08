package storage;

import model.Book;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.logging.Logger;

// Уся робота з файлами для книг винесена в окремий клас.
// Використовуються об'єктні потоки і серіалізація за замовчуванням.
public class BookFileManager {
    private static final Logger log = Logger.getLogger(BookFileManager.class.getName());

    // Збереження набору книг у файл.
    // Масив Book[] записується одним викликом writeObject — серіалізується масив і кожна книга в ньому.
    public void save(Book[] books, String filePath) throws IOException {
        File file = new File(filePath);
        File parent = file.getAbsoluteFile().getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Не вдалося створити папку: " + parent);
        }

        // Кожен потік оголошено окремим ресурсом: try-with-resources закриє обидва (у зворотному порядку),
        // навіть якщо конструктор ObjectOutputStream кине виняток
        try (FileOutputStream fileOut = new FileOutputStream(file);
             ObjectOutputStream out = new ObjectOutputStream(fileOut)) {
            out.writeObject(books);
        }
        log.fine(() -> "Серіалізовано " + books.length + " книг у файл " + file.getAbsolutePath()
                + " (" + file.length() + " байт)");
    }

    // Читання набору книг з файлу (десеріалізація).
    // IOException — файлу немає або він пошкоджений;
    // ClassNotFoundException — у файлі об'єкт класу, якого немає в програмі.
    public Book[] load(String filePath) throws IOException, ClassNotFoundException {
        // Конструктор ObjectInputStream одразу читає заголовок потоку і на пошкодженому файлі кидає виняток.
        // Тому FileInputStream — окремий ресурс: інакше він залишився б відкритим (витік ресурсу).
        try (FileInputStream fileIn = new FileInputStream(filePath);
             ObjectInputStream in = new ObjectInputStream(fileIn)) {
            Object data = in.readObject();
            if (!(data instanceof Book[] books)) {
                throw new IOException("Файл не містить набору книг: " + filePath);
            }
            log.fine(() -> "Десеріалізовано " + books.length + " книг з файлу " + filePath);
            return books;
        }
    }
}
