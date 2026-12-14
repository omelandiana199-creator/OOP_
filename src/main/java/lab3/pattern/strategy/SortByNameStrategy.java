package lab3.pattern.strategy;

import lab3.model.Student;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class SortByNameStrategy implements StudentSortingStrategy {
    private static final Locale UKRAINIAN_LOCALE = Locale.forLanguageTag("uk-UA");

    @Override
    public void sort(List<Student> students) {
        Objects.requireNonNull(students, "Список студентів не може бути null");

        Collator collator = Collator.getInstance(UKRAINIAN_LOCALE);
        collator.setStrength(Collator.SECONDARY);

        Comparator<Student> byName = Comparator.nullsLast(
                Comparator.comparing(
                        SortByNameStrategy::extractName,
                        Comparator.nullsLast(collator::compare)
                )
        );

        students.sort(byName);
    }

    private static String extractName(Student student) {
        String name = student.getName();
        return name != null ? name.trim() : null;
    }
}
