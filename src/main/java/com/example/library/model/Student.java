package com.example.library.model;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Студент и его книги. Книг не меньше пяти.
 */
public final class Student {

    private static final int MIN_BOOKS_COUNT = 5;

    private final String name;
    private final List<Book> books;

    public Student(String name, List<Book> books) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя студента не может быть пустым");
        }
        if (books == null || books.size() < MIN_BOOKS_COUNT) {
            throw new IllegalArgumentException(
                    "У студента «" + name + "» должно быть не меньше " + MIN_BOOKS_COUNT + " книг");
        }
        this.name = name;
        // Копия, чтобы список нельзя было изменить снаружи.
        this.books = List.copyOf(books);
    }

    public String getName() {
        return name;
    }

    public List<Book> getBooks() {
        return books;
    }

    @Override
    public String toString() {
        String titles = books.stream()
                .map(Book::getTitle)
                .collect(Collectors.joining(", "));
        return "Студент " + name + ", книги: " + titles;
    }
}
