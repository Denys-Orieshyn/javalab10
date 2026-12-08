package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BookModelTest {

    private BookModel model;

    @BeforeEach
    void setUp() {
        model = new BookModel();
    }

    // Пошук за автором, введеним з клавіатури: регістр не важливий, знаходяться всі книги автора.
    @Test
    @DisplayName("Пошук за автором без урахування регістру")
    void findByAuthor() {
        assertEquals(2, model.findByAuthor("іван багряний").length);
    }

    // Неіснуюче значення дає порожній масив, а не null.
    @Test
    @DisplayName("Неіснуючий автор -> порожній масив")
    void findByAuthorNotFound() {
        assertEquals(0, model.findByAuthor("Невідомий Автор").length);
    }

    // "Пізніше року" — строго більше.
    @Test
    @DisplayName("Пошук пізніше 2020 року -> 3 книги")
    void findAfterYear() {
        assertEquals(3, model.findPublishedAfterYear(2020).length);
    }

    // setBooks замінює набір книг (так модель отримує книги, прочитані з файлу).
    @Test
    @DisplayName("setBooks замінює поточний набір")
    void setBooksReplacesData() {
        Book book = new Book("Тест", "Автор", "Видавництво", 2024, 100, 99.9);
        model.setBooks(new Book[]{book});

        assertEquals(1, model.getAllBooks().length);
        assertEquals("Тест", model.getAllBooks()[0].getTitle());
    }

    // setBooks копіює масив: зміна масиву ззовні після виклику не впливає на модель.
    @Test
    @DisplayName("setBooks зберігає копію масиву")
    void setBooksCopiesArray() {
        Book[] books = {new Book("Тест", "Автор", "Видавництво", 2024, 100, 99.9)};
        model.setBooks(books);
        books[0] = null;

        assertNotNull(model.getAllBooks()[0]);
    }

    @Test
    @DisplayName("setBooks(null) -> IllegalArgumentException")
    void setBooksNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> model.setBooks(null));
    }
}
