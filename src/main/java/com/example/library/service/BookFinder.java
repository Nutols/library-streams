package com.example.library.service;

import com.example.library.model.Book;
import com.example.library.model.Student;
import com.example.library.sort.BookSortStrategy;
import java.util.List;

/**
 * Находит книгу среди книг всех студентов и выводит год её выпуска.
 */
public class BookFinder {

    private static final int RELEASED_AFTER_YEAR = 2000;
    private static final int BOOKS_LIMIT = 3;

    /** Один стрим без промежуточных переменных. Выводит студентов и итоговый год. */
    public void printYearOfFoundBook(List<Student> students, BookSortStrategy sortStrategy) {
        students.stream()
                .peek(System.out::println)
                .flatMap(student -> student.getBooks().stream()) // все книги в один поток
                .distinct() // работает благодаря equals и hashCode в Book
                .sorted(sortStrategy)
                .filter(book -> book.getYear() > RELEASED_AFTER_YEAR)
                .limit(BOOKS_LIMIT)
                .map(Book::getYear)
                .findFirst()
                .ifPresentOrElse(
                        year -> System.out.println("Год выпуска найденной книги: " + year),
                        () -> System.out.println(
                                "Книг, выпущенных после " + RELEASED_AFTER_YEAR + " года, нет"));
    }
}
