package com.example.library.model;

import java.time.Year;
import java.util.Objects;

/**
 * Книга (неизменяемая).
 * equals и hashCode нужны, чтобы {@code distinct()} находил одинаковые книги.
 */
public final class Book {

    private final String title;
    private final String author;
    private final int pages;
    private final int year;

    public Book(String title, String author, int pages, int year) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Название книги не может быть пустым");
        }
        if (author == null || author.isBlank()) {
            throw new IllegalArgumentException("Автор книги «" + title + "» не указан");
        }
        if (pages <= 0) {
            throw new IllegalArgumentException(
                    "У книги «" + title + "» должно быть больше 0 страниц, а указано " + pages);
        }
        if (year <= 0 || year > Year.now().getValue()) {
            throw new IllegalArgumentException(
                    "У книги «" + title + "» неверный год выпуска: " + year);
        }
        this.title = title;
        this.author = author;
        this.pages = pages;
        this.year = year;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public int getPages() {
        return pages;
    }

    public int getYear() {
        return year;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Book other)) {
            return false;
        }
        return pages == other.pages
                && year == other.year
                && title.equals(other.title)
                && author.equals(other.author);
    }

    @Override
    public int hashCode() {
        return Objects.hash(title, author, pages, year);
    }

    @Override
    public String toString() {
        return "«" + title + "», " + author + ", " + pages + " стр., " + year + " г.";
    }
}
