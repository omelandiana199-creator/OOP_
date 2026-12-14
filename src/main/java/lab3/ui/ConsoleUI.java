package lab3.ui;

import lab3.exception.CourseCapacityExceededException;
import lab3.exception.EntityNotFoundException;
import lab3.functional.StudentFilter;
import lab3.model.Course;
import lab3.model.CourseFormat;
import lab3.model.Faculty;
import lab3.model.Student;
import lab3.pattern.facade.UniversityApiFacade;
import lab3.service.ConcurrencyDemoService;
import lab3.service.FileExportService;
import lab3.service.LoggerService;
import lab3.service.ReportService;
import lab3.service.UniversityService;

import java.io.Console;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Scanner;

public class ConsoleUI {
    private static final int COURSES_PAGE_SIZE = 2;
    private static final int STRING_BENCHMARK_ITERATIONS = 100_000;
    private static final int COLLECTIONS_BENCHMARK_COUNT = 50_000;
    private static final double EXCELLENT_GRADE_THRESHOLD = 90.0;
    private static final String BACKUP_PIN = "1234";
    private static final String REPORT_FILE = "report.txt";
    private static final String TEXT_EXPORT_FILE = "text_data.txt";
    private static final String BINARY_EXPORT_FILE = "binary_data.dat";
    private static final String ZIP_BACKUP_FILE = "backup.zip";
    private static final String RESTORED_BINARY_FILE = "restored_data.dat";

    private final UniversityService universityService;
    private final FileExportService fileService;
    private final ReportService reportService;
    private final LoggerService logger;
    private final Scanner scanner;

    public ConsoleUI(UniversityService universityService,
                     FileExportService fileService,
                     ReportService reportService) {
        this.universityService = Objects.requireNonNull(universityService, "UniversityService не може бути null");
        this.fileService = Objects.requireNonNull(fileService, "FileExportService не може бути null");
        this.reportService = Objects.requireNonNull(reportService, "ReportService не може бути null");
        this.logger = LoggerService.getInstance();
        this.scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    }

    public void start() {
        boolean running = true;
        logger.info("--- ЗАПУСК СИСТЕМИ ---");

        while (running) {
            printMenu();
            if (!scanner.hasNextLine()) {
                logger.info("Потік вводу завершено. Зупинка системи.");
                break;
            }

            String choice = scanner.nextLine().trim();
            logger.info("Користувач обрав пункт меню: " + choice);

            try {
                switch (choice) {
                    case "1" -> displayCoursesPaginated();
                    case "2" -> addStudentUi();
                    case "3" -> addCourseUi();
                    case "4" -> enrollStudentUi();
                    case "5" -> gradeStudentUi();
                    case "6" -> showRecordBookUi();
                    case "7" -> generateReportUi();
                    case "8" -> exportReportUi();
                    case "9" -> importCsvUi();
                    case "10" -> testTextAndBinaryIO();
                    case "11" -> createZipBackupUi();
                    case "12" -> restoreZipBackupUi();
                    case "13" -> cleanLogsUi();
                    case "14" -> deleteStudentUi();
                    case "15" -> demoCopyingUi();
                    case "16" -> findTopStudentUi();
                    case "17" -> printWildcardSummaryUi();
                    case "18" -> runBenchmarkUi();
                    case "19" -> demoLab8FeaturesUi();
                    case "20" -> runCollectionsBenchmarkUi();
                    case "21" -> demoStructuralPatternsUi();
                    case "22" -> demoLambdaAndStreamsUi();
                    case "23" -> demoConcurrencyUi();
                    case "0" -> {
                        universityService.saveAllData();
                        logger.info("--- СИСТЕМА ЗУПИНЕНА ---");
                        System.out.println("Дані збережено. Вихід...");
                        running = false;
                    }
                    default -> System.out.println("Невірний вибір.");
                }
            } catch (NumberFormatException e) {
                System.out.println(" Помилка: Введено текст замість числа!");
            } catch (EntityNotFoundException e) {
                System.out.printf(" Помилка бази: %s (Введений ID: %s)%n", e.getMessage(), e.getEntityId());
            } catch (CourseCapacityExceededException e) {
                System.out.printf(" Помилка лімітів: %s (Студент: %s)%n", e.getMessage(), e.getStudentId());
            } catch (IllegalArgumentException e) {
                System.out.println(" Помилка валідації: " + e.getMessage());
            } catch (Exception e) {
                logger.error("Системна помилка в меню", e);
                System.out.println(" Системна помилка: " + e.getMessage());
            }

            if (running) {
                waitForEnter();
            }
        }
    }

    private void waitForEnter() {
        System.out.print("\n[Натисніть Enter, щоб повернутися до меню...]");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        }
    }

    private void printMenu() {
        System.out.println("\n\n===========================");
        System.out.println(" НАВЧАЛЬНА СИСТЕМА ");
        System.out.println("1. Список курсів (Пагінація)");
        System.out.println("2. Додати студента");
        System.out.println("3. Додати курс");
        System.out.println("4. Записати студента на курс");
        System.out.println("5. Виставити оцінку");
        System.out.println("6. Залікова книжка студента");
        System.out.println("7. Звіт по персоналу");
        System.out.println("8. Експорт форматованого звіту у файл");
        System.out.println("9. Імпорт студента з CSV");
        System.out.println("10. Експорт (Текст та Бінарний формат)");
        System.out.println("11. Створити резервну копію у ZIP");
        System.out.println("12. Відновити дані із ZIP (Потребує PIN)");
        System.out.println("13. Очистити старі логи");
        System.out.println("14. Видалити студента");
        System.out.println("15. Демонстрація копіювання (ЛР4)");
        System.out.println("16. Знайти найкращого студента (Optional - ЛР5)");
        System.out.println("17. Загальний список (Wildcard - ЛР5)");
        System.out.println("18. Бенчмарк рядків (String vs StringBuilder - ЛР6)");
        System.out.println("19. Демонстрація колекцій, ітератора та дерева (ЛР8)");
        System.out.println("20. Бенчмарк колекцій (ArrayList vs LinkedList - ЛР8)");
        System.out.println("21. Структурні патерни (Facade + Decorator - GoF)");
        System.out.println("22. Демо Лямбда-виразів та Stream API (ЛР 12)");
        System.out.println("23. Демо Багатопотоковості та Синхронізації (ЛР 12)");
        System.out.println("0. Вийти та зберегти");
        System.out.print("Оберіть дію: ");
    }

    private void displayCoursesPaginated() {
        List<Course> courses = universityService.getDataRepository().getData().getCourses();
        if (courses.isEmpty()) {
            System.out.println("Список порожній.");
            return;
        }

        int totalPages = (int) Math.ceil((double) courses.size() / COURSES_PAGE_SIZE);
        for (int page = 1; page <= totalPages; page++) {
            System.out.println("\n--- Курси: Сторінка " + page + " з " + totalPages + " ---");
            int startIndex = (page - 1) * COURSES_PAGE_SIZE;
            int endIndex = Math.min(page * COURSES_PAGE_SIZE, courses.size());
            for (int i = startIndex; i < endIndex; i++) {
                System.out.println(courses.get(i));
            }
            if (page < totalPages) {
                System.out.print("Натисніть Enter для наступної сторінки (або 'q' для виходу): ");
                if (!scanner.hasNextLine() || scanner.nextLine().trim().equalsIgnoreCase("q")) {
                    break;
                }
            }
        }
    }

    private void addStudentUi() {
        String id = readLine("ID студента: ");
        String name = readLine("ПІБ: ");
        Faculty faculty = readFaculty();
        universityService.addStudent(id, name, faculty);
        System.out.println("Студента успішно додано.");
    }

    private void deleteStudentUi() {
        String studentId = readLine("Введіть ID: ");
        universityService.removeStudent(studentId);
        System.out.println("Студента з ID " + studentId + " видалено.");
    }

    private void addCourseUi() {
        String cId = readLine("ID курсу: ");
        String title = readLine("Назва: ");
        String tName = readLine("Викладач: ");
        String dep = readLine("Кафедра: ");
        CourseFormat format = readCourseFormat();
        universityService.addCourse(cId, title, tName, dep, format);
        System.out.println("Курс \"" + title + "\" успішно додано.");
    }

    private void enrollStudentUi() throws CourseCapacityExceededException {
        String sId = readLine("ID студента: ");
        String cId = readLine("ID курсу: ");
        universityService.enrollStudent(sId, cId);
        System.out.println("Студента (ID: " + sId + ") успішно записано на курс (ID: " + cId + ").");
    }

    private void gradeStudentUi() {
        String sId = readLine("ID студента: ");
        String cId = readLine("ID курсу: ");
        int grade = Integer.parseInt(readLine("Оцінка: "));
        universityService.gradeStudent(sId, cId, grade);
        System.out.println("Оцінку " + grade + " успішно виставлено.");
    }
    private void showRecordBookUi() {
        String sId = readLine("ID студента: ");
        Student student = universityService.findStudentById(sId);
        System.out.println("\n ЗАЛІКОВА КНИЖКА: " + student.getName());
        if (student.getGrades().isEmpty()) {
            System.out.println("Оцінок поки немає.");
            return;
        }
        student.getGrades().forEach((courseId, grade) ->
                System.out.println("- " + universityService.findCourseById(courseId).getTitle() + ": " + grade)
        );
    }

    private void generateReportUi() {
        reportService.generateUniversityReport()
                .forEach(r -> System.out.println(r.name() + " | " + r.role()));
    }

    private void exportReportUi() {
        reportService.exportFormattedReport(REPORT_FILE);
    }

    private void importCsvUi() {
        System.out.println("Формат CSV: ID;ПІБ;Факультет(ФІТІС/ФЕУ/ФГТ);Email;Телефон");
        System.out.println("Приклад: WEB-25;Омельян Діана;ФІТІС;omeliandiana@gmail.com;+380956876358");
        String csvLine = readLine("> CSV: ");
        if (csvLine.isBlank()) {
            System.out.println("Імпорт скасовано: рядок CSV порожній.");
            return;
        }
        fileService.importStudentFromCsvLine(csvLine);
        System.out.println("Студента успішно імпортовано з CSV.");
    }

    private void testTextAndBinaryIO() {
        fileService.exportDataToText(TEXT_EXPORT_FILE);
        fileService.exportDataToBinary(BINARY_EXPORT_FILE);
        System.out.println("Дані експортовано у файли: " + TEXT_EXPORT_FILE + " та " + BINARY_EXPORT_FILE);
    }

    private void createZipBackupUi() {
        fileService.createZipBackup(BINARY_EXPORT_FILE, ZIP_BACKUP_FILE);
        System.out.println("Резервну копію успішно створено: " + ZIP_BACKUP_FILE);
    }

    private void restoreZipBackupUi() {
        String pin = readPin();
        if (BACKUP_PIN.equals(pin)) {
            fileService.extractAndImportZipBackup(ZIP_BACKUP_FILE, RESTORED_BINARY_FILE);
            System.out.println("Відновлення з архіву " + ZIP_BACKUP_FILE + " виконано.");
        } else {
            System.out.println(" Невірний PIN.");
        }
    }

    private void cleanLogsUi() {
        logger.cleanOldLogs();
    }

    private void demoCopyingUi() {
        Student original = new Student("S-999", "Іван", Faculty.IT);
        original.enrollCourse("JAVA");
        original.setGrade("JAVA", 90);

        Student shallow = original.shallowCopy();
        Student deep = original.deepCopy();

        shallow.setGrade("JAVA", 60);
        deep.setGrade("JAVA", 100);

        System.out.println("Оригінал після змін: " + original.getGrades());
        System.out.println("Поверхнева: " + shallow.getGrades());
        System.out.println("Глибока: " + deep.getGrades());
    }

    private void findTopStudentUi() {
        Faculty faculty = readFaculty();
        universityService.findTopStudentByFaculty(faculty).ifPresentOrElse(
                topStudent -> {
                    double maxGrade = topStudent.getAverageGrade();
                    List<String> topNames = universityService.getStudentRepo().findAll().stream()
                            .filter(s -> s.getFaculty() == faculty && Double.compare(s.getAverageGrade(), maxGrade) == 0)
                            .map(Student::getName)
                            .toList();
                    System.out.printf("Найкращий (%.2f): %s%n", maxGrade, String.join(", ", topNames));
                },
                () -> System.out.println("Немає студентів.")
        );
    }


    private void printWildcardSummaryUi() {
        reportService.printPersonsSummary(universityService.getStudentRepo().findAll());
    }

    private void runBenchmarkUi() {
        long start1 = System.nanoTime();
        String s = "";
        for (int i = 0; i < STRING_BENCHMARK_ITERATIONS; i++) {
            s += "A";
        }
        long duration1Ms = (System.nanoTime() - start1) / 1_000_000L;

        long start2 = System.nanoTime();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < STRING_BENCHMARK_ITERATIONS; i++) {
            sb.append("A");
        }
        long duration2Ms = (System.nanoTime() - start2) / 1_000_000L;

        System.out.printf("String (+): %d мс (довжина: %d), StringBuilder: %d мс (довжина: %d)%n",
                duration1Ms, s.length(), duration2Ms, sb.length());
    }

    private void runCollectionsBenchmarkUi() {
        int insertions = COLLECTIONS_BENCHMARK_COUNT / 10;
        List<Integer> al = new ArrayList<>(COLLECTIONS_BENCHMARK_COUNT + insertions);
        List<Integer> ll = new LinkedList<>();
        for (int i = 0; i < COLLECTIONS_BENCHMARK_COUNT; i++) {
            al.add(i);
            ll.add(i);
        }

        long start1 = System.nanoTime();
        for (int i = 0; i < insertions; i++) {
            al.add(COLLECTIONS_BENCHMARK_COUNT / 2, -1);
        }
        long duration1Ms = (System.nanoTime() - start1) / 1_000_000L;

        long start2 = System.nanoTime();
        ListIterator<Integer> it = ll.listIterator(COLLECTIONS_BENCHMARK_COUNT / 2);
        for (int i = 0; i < insertions; i++) {
            it.add(-1);
        }
        long duration2Ms = (System.nanoTime() - start2) / 1_000_000L;

        System.out.printf("ArrayList: %d мс, LinkedList: %d мс%n", duration1Ms, duration2Ms);
    }

    private void demoLab8FeaturesUi() {
        universityService.sortStudentsDemo();
        universityService.showGradesTreeMapDemo();
    }

    private void demoStructuralPatternsUi() {
        UniversityApiFacade api = new UniversityApiFacade(universityService, fileService, reportService);
        api.registerNewStudent("11", "Андрієнко Богдан", "ФІТІС");
        System.out.println(api.getFullyDecoratedReport());
    }

    // ЛР 12: Функціональні інтерфейси та Stream API
    private void demoLambdaAndStreamsUi() {
        System.out.println("\n--- ДЕМОНСТРАЦІЯ ЛЯМБДА-ВИРАЗІВ ТА STREAM API ---");

        // Використання власного @FunctionalInterface
        StudentFilter excellentStudents = student -> student.getAverageGrade() >= EXCELLENT_GRADE_THRESHOLD;
        long count = universityService.countStudentsByCustomFilter(excellentStudents);
        System.out.println("Кількість відмінників (через власний інтерфейс): " + count);

        // Вбудовані інтерфейси
        System.out.println("Студенти факультету ІТ (через вбудовані інтерфейси):");
        universityService.printStudentNamesWithBuiltInFunctions(s -> s.getFaculty() == Faculty.IT);
    }

    // Багатопотоковість
    private void demoConcurrencyUi() {
        ConcurrencyDemoService concurrencyService = new ConcurrencyDemoService();
        concurrencyService.demoRaceConditionAndSync();
        concurrencyService.demoProducerConsumer();
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine().trim() : "";
    }

    private Faculty readFaculty() {
        String choice = readLine("Факультет (1-ФІТІС, 2-ФЕУ, 3-ФГТ): ");
        return switch (choice) {
            case "2" -> Faculty.ECONOMICS;
            case "3" -> Faculty.HUMANITARIAN;
            default -> Faculty.IT;
        };
    }

    private CourseFormat readCourseFormat() {
        String choice = readLine("Формат навчання (1-Очне, 2-Дистанційне, 3-Гібридне): ");
        return switch (choice) {
            case "1" -> CourseFormat.OFFLINE;
            case "3" -> CourseFormat.HYBRID;
            default -> CourseFormat.ONLINE;
        };
    }

    private String readPin() {
        Console console = System.console();
        if (console != null) {
            char[] passwordChars = console.readPassword(" PIN (1234): ");
            if (passwordChars == null) {
                return "";
            }
            String pin = new String(passwordChars).trim();
            Arrays.fill(passwordChars, '\0');
            return pin;
        }
        return readLine(" PIN (1234): ");
    }
}
