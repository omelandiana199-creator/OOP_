package lab3.model;

import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

// ЛР 8: Власний ітератор для колекції об'єктів
public class StudentGroup implements Iterable<Student> {
    private final List<Student> students;

    public StudentGroup(List<Student> students) {
        Objects.requireNonNull(students, "Список студентів не може бути null");
        this.students = List.copyOf(students);
    }

    @Override
    public Iterator<Student> iterator() {
        return new Iterator<>() {
            private int currentIndex = 0;

            @Override
            public boolean hasNext() {
                return currentIndex < students.size();
            }

            @Override
            public Student next() {
                if (!hasNext()) {
                    throw new NoSuchElementException("У групі більше немає студентів");
                }
                return students.get(currentIndex++);
            }
        };
    }
}
