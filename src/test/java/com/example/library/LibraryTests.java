package com.example.library;

import com.example.library.io.StudentFileReader;
import com.example.library.model.Book;
import com.example.library.model.Student;
import com.example.library.service.BookFinder;
import com.example.library.sort.BookSortStrategy;
import com.example.library.sort.PagesSortStrategy;
import com.example.library.sort.TitleSortStrategy;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

/**
 * Простые тесты без библиотек: запустите main, в конце будет итог.
 */
public final class LibraryTests {

    /** Один тест: код, который должен отработать без ошибок. */
    private interface Check {
        void run() throws Exception;
    }

    private static int passed;
    private static int failed;

    private LibraryTests() {
    }

    public static void main(String[] args) {
        System.out.println("Book");
        test("одинаковые книги считаются равными, и distinct() убирает повтор", () -> {
            Book first = new Book("Чистый код", "Роберт Мартин", 464, 2008);
            Book same = new Book("Чистый код", "Роберт Мартин", 464, 2008);
            expect(first.equals(same) && first.hashCode() == same.hashCode(), "equals/hashCode");
            expect(Stream.of(first, same).distinct().count() == 1, "distinct оставил дубликат");
        });
        test("книга с нулём страниц некорректна", () ->
                expectIllegalArgument(() -> new Book("Название", "Автор", 0, 2000)));
        test("книга из будущего некорректна", () ->
                expectIllegalArgument(() -> new Book("Название", "Автор", 100, 3000)));

        System.out.println("Student");
        test("у студента меньше 5 книг: IllegalArgumentException", () ->
                expectIllegalArgument(() -> new Student("Иван", booksOf(4))));
        test("у студента ровно 5 книг: всё хорошо", () ->
                expect(new Student("Иван", booksOf(5)).getBooks().size() == 5, "размер списка"));
        test("список книг студента нельзя изменить снаружи", () -> {
            Student student = new Student("Иван", booksOf(5));
            try {
                student.getBooks().add(book("Лишняя", 100, 2020));
                throw new AssertionError("список удалось изменить");
            } catch (UnsupportedOperationException expected) {
                // так и должно быть
            }
        });

        System.out.println("Sort strategies");
        test("PagesSortStrategy: по страницам, при равенстве по названию", () -> {
            List<Book> sorted = Stream.of(book("Б", 300, 2001), book("А", 300, 2002), book("В", 100, 2003))
                    .sorted(new PagesSortStrategy()).toList();
            expect(titles(sorted).equals("В,А,Б"), "получилось " + titles(sorted));
        });
        test("TitleSortStrategy: по алфавиту", () -> {
            List<Book> sorted = Stream.of(book("Б", 300, 2001), book("А", 500, 2002), book("В", 100, 2003))
                    .sorted(new TitleSortStrategy()).toList();
            expect(titles(sorted).equals("А,Б,В"), "получилось " + titles(sorted));
        });

        System.out.println("StudentFileReader");
        test("читает студентов из файла, блоки разделены пустой строкой", () -> {
            Path file = writeTemp(studentBlock("Иван") + "\n\n" + studentBlock("Мария") + "\n");
            List<Student> students = new StudentFileReader().read(file);
            expect(students.size() == 2, "студентов: " + students.size());
            expect(students.get(1).getName().equals("Мария"), "имя второго студента");
            Files.delete(file);
        });
        test("строка книги в неверном формате", () -> {
            Path file = writeTemp("Иван\nКнига;Автор;100\n");
            expectIllegalArgument(() -> new StudentFileReader().read(file));
            Files.delete(file);
        });
        test("в файле вместо страниц не число", () -> {
            Path file = writeTemp("Иван\nКнига;Автор;много;2000\n");
            expectIllegalArgument(() -> new StudentFileReader().read(file));
            Files.delete(file);
        });
        test("в файле у студента меньше 5 книг", () -> {
            Path file = writeTemp("Иван\nКнига;Автор;100;2000\n");
            expectIllegalArgument(() -> new StudentFileReader().read(file));
            Files.delete(file);
        });
        test("несуществующий файл даёт IOException", () -> {
            try {
                new StudentFileReader().read(Path.of("no-such-file.txt"));
                throw new AssertionError("ожидалась ошибка чтения файла");
            } catch (IOException expected) {
                // так и должно быть
            }
        });

        System.out.println("BookFinder");
        test("находит год: PagesSortStrategy выбирает самую тонкую книгу после 2000", () -> {
            String output = runFinder(new PagesSortStrategy(), studentsWithTwoNewBooks());
            expect(output.contains("Год выпуска найденной книги: 2020"), output);
        });
        test("другая стратегия даёт другой результат (по названию это 2010)", () -> {
            String output = runFinder(new TitleSortStrategy(), studentsWithTwoNewBooks());
            expect(output.contains("Год выпуска найденной книги: 2010"), output);
        });
        test("если новых книг нет, выводится сообщение", () -> {
            String output = runFinder(new PagesSortStrategy(), List.of(new Student("Иван", booksOf(5))));
            expect(output.contains("Книг, выпущенных после 2000 года, нет"), output);
        });
        test("выводятся только студенты и итог, без списков книг", () -> {
            List<Student> students = List.of(
                    new Student("Иван", booksOf(5)), new Student("Мария", booksOf(6)));
            String output = runFinder(new PagesSortStrategy(), students);
            // Две строки со студентами и одна с итогом, больше ничего.
            expect(output.lines().count() == 3, "строк: " + output.lines().count() + "\n" + output);
        });

        System.out.println();
        System.out.println("Пройдено: " + passed + ", упало: " + failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    // ---------- вспомогательные методы ----------

    private static void test(String name, Check check) {
        try {
            check.run();
            passed++;
            System.out.println("  [OK]   " + name);
        } catch (Exception | AssertionError e) {
            failed++;
            System.out.println("  [FAIL] " + name + " -> " + e);
        }
    }

    private static void expect(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectIllegalArgument(Check check) throws Exception {
        try {
            check.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("ожидался IllegalArgumentException");
    }

    private static Book book(String title, int pages, int year) {
        return new Book(title, "Автор", pages, year);
    }

    /** Старые «заполнители» (до 2000 года), чтобы у студента набралось 5 книг. */
    private static List<Book> booksOf(int count) {
        List<Book> books = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            books.add(book("Старая книга " + i, 100 + i, 1990));
        }
        return books;
    }

    private static List<Student> studentsWithTwoNewBooks() {
        List<Book> books = new ArrayList<>(booksOf(3));
        books.add(book("Альфа", 500, 2010));
        books.add(book("Омега", 100, 2020));
        return List.of(new Student("Иван", books));
    }

    private static String studentBlock(String name) {
        return name + "\n" + String.join("\n",
                "Книга 1;Автор;100;1990", "Книга 2;Автор;110;1991", "Книга 3;Автор;120;1992",
                "Книга 4;Автор;130;1993", "Книга 5;Автор;140;1994");
    }

    private static Path writeTemp(String content) throws IOException {
        Path file = Files.createTempFile("students", ".txt");
        Files.writeString(file, content, StandardCharsets.UTF_8);
        return file;
    }

    private static String titles(List<Book> books) {
        return String.join(",", books.stream().map(Book::getTitle).toList());
    }

    /** Запускает поиск и возвращает всё, что он напечатал в консоль. */
    private static String runFinder(BookSortStrategy strategy, List<Student> students) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
        try {
            new BookFinder().printYearOfFoundBook(students, strategy);
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
