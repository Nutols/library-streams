package com.example.library.io;

import com.example.library.model.Book;
import com.example.library.model.Student;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Читает студентов из файла. Студенты разделены пустой строкой: первая строка блока это имя,
 * остальные это книги в формате: название;автор;страниц;год.
 */
public class StudentFileReader {

    private static final String FIELD_SEPARATOR = ";";
    private static final int BOOK_FIELDS_COUNT = 4;

    /**
     * @throws IOException              если файл не удалось прочитать
     * @throws IllegalArgumentException если данные в файле некорректны
     */
    public List<Student> read(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        List<Student> students = new ArrayList<>();
        for (List<String> block : splitIntoBlocks(lines)) {
            students.add(parseStudent(block));
        }
        return students;
    }

    /** Один блок (группа строк между пустыми строками) это один студент. */
    private List<List<String>> splitIntoBlocks(List<String> lines) {
        List<List<String>> blocks = new ArrayList<>();
        List<String> current = new ArrayList<>();
        for (String line : lines) {
            if (line.isBlank()) {
                if (!current.isEmpty()) {
                    blocks.add(current);
                    current = new ArrayList<>();
                }
            } else {
                current.add(line.trim());
            }
        }
        if (!current.isEmpty()) {
            blocks.add(current);
        }
        return blocks;
    }

    private Student parseStudent(List<String> block) {
        String name = block.get(0);
        List<Book> books = block.stream()
                .skip(1)
                .map(this::parseBook)
                .toList();
        return new Student(name, books);
    }

    private Book parseBook(String line) {
        String[] fields = line.split(FIELD_SEPARATOR, -1);
        if (fields.length != BOOK_FIELDS_COUNT) {
            throw new IllegalArgumentException(
                    "Ожидается «название;автор;страниц;год», а в файле: " + line);
        }
        try {
            return new Book(
                    fields[0].trim(),
                    fields[1].trim(),
                    Integer.parseInt(fields[2].trim()),
                    Integer.parseInt(fields[3].trim()));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    "Число страниц и год должны быть числами, а в файле: " + line, e);
        }
    }
}
