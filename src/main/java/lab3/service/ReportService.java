package lab3.service;

import lab3.dto.PersonInfo;
import lab3.model.Person;
import lab3.model.Student;
import lab3.model.Teacher;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class ReportService {
    private static final int TABLE_WIDTH = 63;
    private static final int HEADER_INNER_WIDTH = TABLE_WIDTH - 2;
    private static final String BORDER_STARS = "*".repeat(TABLE_WIDTH);
    private static final String BORDER_DASHES = "-".repeat(TABLE_WIDTH);
    private static final String BORDER_EQUALS = "=".repeat(TABLE_WIDTH);

    private final UniversityService universityService;
    private final LoggerService logger = LoggerService.getInstance();

    public ReportService(UniversityService universityService) {
        this.universityService = Objects.requireNonNull(universityService, "UniversityService не може бути null");
    }

    public List<PersonInfo> generateUniversityReport() {
        List<Person> allPeople = new ArrayList<>();
        allPeople.addAll(universityService.getDataRepository().getData().getTeachers());
        allPeople.addAll(universityService.getStudentRepo().findAll());

        List<PersonInfo> report = new ArrayList<>(allPeople.size());
        for (Person p : allPeople) {
            if (p == null) {
                continue;
            }
            String roleDetails = resolveRoleDetails(p);
            report.add(new PersonInfo(safeText(p.getName()), roleDetails, safeText(p.getDailyTask())));
        }
        return report;
    }

    public void exportFormattedReport(String filename) {
        Objects.requireNonNull(filename, "Ім'я файлу звіту не може бути null");
        if (filename.isBlank()) {
            throw new IllegalArgumentException("Ім'я файлу звіту не може бути порожнім");
        }

        Path path = Path.of(filename.trim());
        String nl = System.lineSeparator();
        StringBuilder sb = new StringBuilder();

        // ЛР 6: Операції append
        sb.append(BORDER_STARS).append(nl)
                .append(centerInBorder("ЗВІТ", HEADER_INNER_WIDTH)).append(nl)
                .append(centerInBorder("УНІВЕРСИТЕТУ", HEADER_INNER_WIDTH)).append(nl)
                .append(BORDER_STARS).append(nl)
                .append(nl)
                .append(BORDER_DASHES).append(nl)
                .append("|")
                // ЛР 6: Використання String.format для вирівнювання
                .append(String.format(" %-10.10s ", "ID"))
                .append("|")
                .append(String.format(" %-25.25s ", "ПІБ"))
                .append("|")
                .append(String.format(" %-18.18s ", "Роль"))
                .append("|").append(nl)
                .append(BORDER_DASHES).append(nl);

        for (Student s : universityService.getStudentRepo().findAll()) {
            if (s == null) {
                continue;
            }
            sb.append("|")
                    .append(String.format(" %-10.10s ", safeText(s.getId())))
                    .append("|")
                    .append(String.format(" %-25.25s ", safeText(s.getName())))
                    .append("|")
                    .append(String.format(" %-18.18s ", "Студент"))
                    .append("|").append(nl);
        }
        sb.append(BORDER_EQUALS).append(nl);

        String reportContent = sb.toString();

        // ЛР 6: Використання PrintWriter для виведення у файл
        try {
            Path parentDir = path.toAbsolutePath().normalize().getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }

            try (PrintWriter writer = new PrintWriter(Files.newBufferedWriter(path, StandardCharsets.UTF_8))) {
                writer.print(reportContent); // Запис у файл
                writer.flush();
                if (writer.checkError()) {
                    throw new IOException("Помилка запису у потік PrintWriter для файлу: " + path);
                }
            }

            System.out.print(reportContent); // Вивід форматованого звіту в консоль
            System.out.println("✅ Звіт успішно згенеровано та збережено у " + filename);
        } catch (IOException e) {
            logger.error("Помилка запису звіту", e);
        }
    }

    // ЛР 5: Узагальнений метод з використанням wildcard (? extends)
    public void printPersonsSummary(List<? extends Person> people) {
        Objects.requireNonNull(people, "Список осіб не може бути null");

        System.out.println("\n--- ЗАГАЛЬНИЙ СПИСОК (Wildcard Обробка) ---");
        for (Person p : people) {
            if (p == null) {
                continue;
            }
            // Поліморфний виклик методів для будь-якого нащадка Person (Student чи Teacher)
            System.out.printf("ID: %s | Роль: %s | ПІБ: %s%n",
                    safeText(p.getId()), safeText(p.getRole()), safeText(p.getName()));
        }
    }

    private static String resolveRoleDetails(Person person) {
        if (person instanceof Student s) {
            String facultyDescription = s.getFaculty() != null ? s.getFaculty().getDescription() : "Не вказано";
            return "Вчиться: " + facultyDescription;
        }
        if (person instanceof Teacher) {
            return "Викладає";
        }
        return safeText(person.getRole());
    }

    private static String centerInBorder(String text, int innerWidth) {
        int padding = Math.max(0, innerWidth - text.length());
        int leftPadding = padding / 2;
        int rightPadding = padding - leftPadding;
        return "*" + " ".repeat(leftPadding) + text + " ".repeat(rightPadding) + "*";
    }

    private static String safeText(String value) {
        return value != null ? value : "";
    }
}
