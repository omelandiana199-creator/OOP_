package lab3.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Student extends Person implements Comparable<Student>, Cloneable {
    private Faculty faculty;
    private Map<String, Integer> grades;

    public Student(String id, String name, Faculty faculty) {
        super(id, name);
        this.faculty = Objects.requireNonNull(faculty, "Факультет не може бути null");
        this.grades = new HashMap<>();
    }

    public Faculty getFaculty() {
        return faculty;
    }

    public void setFaculty(Faculty faculty) {
        this.faculty = Objects.requireNonNull(faculty, "Факультет не може бути null");
    }

    public Map<String, Integer> getGrades() {
        return Collections.unmodifiableMap(grades);
    }

    public void enrollCourse(String courseId) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("ID курсу не може бути порожнім");
        }
        grades.putIfAbsent(courseId, 0);
    }

    public void setGrade(String courseId, int grade) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("ID курсу не може бути порожнім");
        }
        if (grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Оцінка має бути в межах від 0 до 100");
        }
        if (grades.containsKey(courseId)) {
            grades.put(courseId, grade);
        }
    }

    public double getAverageGrade() {
        return grades.values()
                .stream()
                .mapToInt(Integer::intValue)
                .average()
                .orElse(0.0);
    }

    // Реалізація абстрактних методів
    @Override
    public String getRole() {
        return "Студент";
    }

    @Override
    public String getDailyTask() {
        return "Відвідувати лекції та складати лабораторні роботи";
    }

    @Override
    public int compareTo(Student o) {
        Objects.requireNonNull(o, "Об'єкт для порівняння не може бути null");
        int nameCompare = this.getName().compareToIgnoreCase(o.getName());
        if (nameCompare != 0) {
            return nameCompare;
        }
        return this.getId().compareTo(o.getId());
    }

    // ЛР 4: equals, hashCode, toString
    // Обґрунтування: Два студенти вважаються ідентичними виключно за унікальним ID.
    // Ім'я чи факультет можуть змінюватися (зміна прізвища або переведення),
    // тому ці поля не беруть участі у порівнянні.
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Student student = (Student) o;
        return Objects.equals(getId(), student.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public String toString() {
        return String.format("Студент [ID: %s, ПІБ: %s, Факультет: %s, Сер.бал: %.2f]",
                getId(), getName(), faculty.getDescription(), getAverageGrade());
    }

    // ЛР 4: Копіювання
    // Поверхневе копіювання: колекція grades передається за посиланням.
    public Student shallowCopy() {
        try {
            return (Student) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Помилка копіювання", e);
        }
    }

    // Глибоке копіювання: створюється повністю незалежний об'єкт колекції grades.
    public Student deepCopy() {
        try {
            Student cloned = (Student) super.clone();
            cloned.grades = new HashMap<>(this.grades);
            return cloned;
        } catch (CloneNotSupportedException e) {
            throw new AssertionError("Помилка копіювання", e);
        }
    }
}
