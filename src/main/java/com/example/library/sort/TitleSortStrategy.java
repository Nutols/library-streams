package com.example.library.sort;

import com.example.library.model.Book;

/**
 * По названию в алфавитном порядке.
 */
public class TitleSortStrategy implements BookSortStrategy {

    @Override
    public int compare(Book first, Book second) {
        return first.getTitle().compareToIgnoreCase(second.getTitle());
    }
}
