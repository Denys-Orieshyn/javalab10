package storage;

import model.Book;
import model.BookModel;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class BookFileManagerTest {

    @TempDir
    Path tempDir;

    private final BookFileManager manager = new BookFileManager();

    // Записали масив книг у файл, прочитали назад — отримали ті самі книги в тому самому порядку.
    @Test
    @DisplayName("Збереження і читання повертають той самий набір книг")
    void saveAndLoad() throws IOException, ClassNotFoundException {
        Book[] original = new BookModel().getAllBooks();
        String file = tempDir.resolve("books.dat").toString();

        manager.save(original, file);
        Book[] loaded = manager.load(file);

        assertEquals(original.length, loaded.length);
        for (int i = 0; i < original.length; i++) {
            assertEquals(original[i].toString(), loaded[i].toString());
        }
    }

    // Після десеріалізації це нові об'єкти в пам'яті, а не ті самі посилання.
    @Test
    @DisplayName("Прочитані книги — нові об'єкти")
    void loadedBooksAreNewObjects() throws IOException, ClassNotFoundException {
        Book[] original = {new Book("Кобзар", "Тарас Шевченко", "Фоліо", 2015, 720, 450.0)};
        String file = tempDir.resolve("one.dat").toString();

        manager.save(original, file);
        Book[] loaded = manager.load(file);

        assertNotSame(original[0], loaded[0]);
        assertEquals(original[0].getTitle(), loaded[0].getTitle());
        assertEquals(original[0].getPrice(), loaded[0].getPrice(), 0.001);
    }

    // Якщо папки зі шляху ще немає, вона створюється.
    @Test
    @DisplayName("save створює відсутні папки")
    void saveCreatesDirectories() throws IOException {
        Path file = tempDir.resolve("a/b/books.dat");

        manager.save(new BookModel().getAllBooks(), file.toString());

        assertTrue(Files.exists(file));
    }

    // Неіснуючий файл — IOException.
    @Test
    @DisplayName("Читання неіснуючого файлу -> IOException")
    void loadMissingFileThrows() {
        String missing = tempDir.resolve("missing.dat").toString();

        assertThrows(IOException.class, () -> manager.load(missing));
    }

    // Файл, у якому записано не масив книг, а інший об'єкт — IOException з поясненням.
    @Test
    @DisplayName("Файл з іншим об'єктом -> IOException")
    void loadWrongContentThrows() throws IOException {
        Path file = tempDir.resolve("string.dat");
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(file))) {
            out.writeObject("це не книги");
        }

        assertThrows(IOException.class, () -> manager.load(file.toString()));
    }

    // Звичайний текстовий файл не є серіалізованим потоком — IOException.
    @Test
    @DisplayName("Пошкоджений файл -> IOException")
    void loadCorruptedFileThrows() throws IOException {
        Path file = tempDir.resolve("text.dat");
        Files.writeString(file, "просто текст");

        assertThrows(IOException.class, () -> manager.load(file.toString()));
    }
}
