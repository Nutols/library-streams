package com.example.library.sort;

import com.example.library.model.Book;

/**
 * По количеству страниц, при равенстве по названию.
 */
public class PagesSortStrategy implements BookSortStrategy {

    @Override
    public int compare(Book first, Book second) {
        int byPages = Integer.compare(first.getPages(), second.getPages());
        if (byPages != 0) {
            return byPages;
        }
        return first.getTitle().compareToIgnoreCase(second.getTitle());
    }
}
