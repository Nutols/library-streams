package com.example.library.sort;

import com.example.library.model.Book;
import java.util.Comparator;

/**
 * Стратегия сортировки книг. Это компаратор, поэтому её можно передать прямо в {@code sorted()}.
 */
public interface BookSortStrategy extends Comparator<Book> {
}
