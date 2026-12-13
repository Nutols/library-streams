# Студенты и книги (Stream API)

Файл `students.txt` лежит в корне проекта. Студенты разделены пустой строкой:
первая строка блока это имя, дальше книги в виде `название;автор;страниц;год`.
У каждого студента должно быть не меньше 5 книг.

Запуск (JDK 17+):
```
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -Dstdout.encoding=UTF-8 -cp out com.example.library.Main
java -Dstdout.encoding=UTF-8 -cp out com.example.library.LibraryTests
```
