package lab3.pattern.strategy;

import lab3.model.Student;

import java.util.List;

/**
 * Контракт стратегії сортування списку студентів.
 */
@FunctionalInterface
public interface StudentSortingStrategy {

    /**
     * Сортує переданий список студентів на місці за визначеним критерієм.
     *
     * @param students змінний список студентів для сортування (не може бути null)
     * @throws NullPointerException          якщо список дорівнює null
     * @throws UnsupportedOperationException якщо передано незмінний список
     */
    void sort(List<Student> students);
}
