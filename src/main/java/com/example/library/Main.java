package com.example.library;

import com.example.library.io.StudentFileReader;
import com.example.library.model.Student;
import com.example.library.service.BookFinder;
import com.example.library.sort.PagesSortStrategy;
import java.io.IOException;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.List;

/**
 * Файл со студентами можно передать первым аргументом, по умолчанию students.txt.
 */
public final class Main {

    private static final String DEFAULT_FILE = "students.txt";

    private Main() {
    }

    public static void main(String[] args) {
        Path file = Path.of(args.length > 0 ? args[0] : DEFAULT_FILE);
        try {
            List<Student> students = new StudentFileReader().read(file);
            new BookFinder().printYearOfFoundBook(students, new PagesSortStrategy());
        } catch (NoSuchFileException e) {
            System.out.println("Файл не найден: " + file.toAbsolutePath());
        } catch (IOException e) {
            System.out.println("Не удалось прочитать файл " + file + ": " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Ошибка в данных: " + e.getMessage());
        }
    }
}
