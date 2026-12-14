package lab3.pattern.strategy;

import lab3.model.Faculty;
import lab3.model.Student;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class SortByFacultyStrategy implements StudentSortingStrategy {
    private static final Locale UKRAINIAN_LOCALE = Locale.forLanguageTag("uk-UA");

    @Override
    public void sort(List<Student> students) {
        Objects.requireNonNull(students, "Список студентів не може бути null");

        Collator collator = Collator.getInstance(UKRAINIAN_LOCALE);
        Comparator<Student> byFacultyDescription = Comparator.nullsLast(
                Comparator.comparing(
                        SortByFacultyStrategy::extractFacultyDescription,
                        Comparator.nullsLast(collator::compare)
                )
        );

        students.sort(byFacultyDescription);
    }

    private static String extractFacultyDescription(Student student) {
        Faculty faculty = student.getFaculty();
        return faculty != null ? faculty.getDescription() : null;
    }
}
