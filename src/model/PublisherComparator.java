package model;

import java.util.Comparator;

public class PublisherComparator implements Comparator<Book> {
    @Override
    public int compare(Book b1, Book b2) {
        int publisherCmp = b1.getPublisher().compareToIgnoreCase(b2.getPublisher());
        if (publisherCmp != 0) {
            return publisherCmp;
        }
        // Додаткове сортування за назвою, якщо видавництва однакові
        return b1.getTitle().compareToIgnoreCase(b2.getTitle());
    }
}
