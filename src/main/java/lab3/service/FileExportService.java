package lab3.service;

import lab3.model.Faculty;
import lab3.model.Student;
import lab3.model.Teacher;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import java.util.zip.ZipOutputStream;

public class FileExportService {

    private final UniversityService universityService;
    private final LoggerService logger = LoggerService.getInstance();

    // ЛР 6: регулярні вирази для валідації
    private static final Pattern ID_PATTERN = Pattern.compile("^S-\\d{3,4}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[\\w.-]+@[a-zA-Z\\d.-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+380\\d{9}$");

    public FileExportService(UniversityService universityService) {
        this.universityService = Objects.requireNonNull(universityService, "UniversityService не може бути null");
    }

    public void exportDataToText(String filename) {
        Path path = resolvePath(filename, "Ім'я файлу");
        try {
            ensureParentDirectoryExists(path);
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                writer.write("--- СТУДЕНТИ ---");
                writer.newLine();
                for (Student s : universityService.getStudentRepo().findAll()) {
                    if (s == null) {
                        continue;
                    }
                    String facultyDescription = s.getFaculty() != null ? s.getFaculty().getDescription() : "";
                    writer.write(s.getId() + ";" + s.getName() + ";" + facultyDescription);
                    writer.newLine();
                }

                writer.write("--- ВИКЛАДАЧІ ---");
                writer.newLine();
                for (Teacher t : universityService.getDataRepository().getData().getTeachers()) {
                    if (t == null) {
                        continue;
                    }
                    writer.write(t.getId() + ";" + t.getName() + ";" + t.getDepartment());
                    writer.newLine();
                }
            }
            universityService.getEventPublisher().notifyObservers("INFO", "Експорт в TXT: " + filename);
        } catch (IOException e) {
            logger.error("Помилка експорту в TXT", e);
        }
    }

    // ЛР 7: Завантаження даних у текстовому форматі через BufferedReader
    public void importDataFromText(String filename) {
        Path path = resolvePath(filename, "Ім'я файлу");
        if (!Files.isRegularFile(path)) {
            logger.info("Файл для імпорту не знайдено: " + filename);
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("---") || line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(";", -1);
                if (parts.length >= 3) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    String facultyRaw = parts[2].trim();
                    if (id.startsWith("S-") && !name.isBlank()) {
                        Faculty fac = parseFacultyFromText(facultyRaw);
                        universityService.addStudent(id, name, fac);
                    }
                }
            }
            universityService.getEventPublisher().notifyObservers("INFO", "Дані імпортовано з TXT: " + filename);
        } catch (IOException e) {
            logger.error("Помилка читання TXT", e);
        }
    }

    public void exportDataToBinary(String filename) {
        Path path = resolvePath(filename, "Ім'я файлу");
        try {
            writeBinaryData(path);
            universityService.getEventPublisher().notifyObservers("INFO", "Експорт в BIN: " + filename);
        } catch (IOException e) {
            logger.error("Помилка бінарного експорту", e);
        }
    }

    public void importDataFromBinary(String filename) {
        Path path = resolvePath(filename, "Ім'я файлу");
        if (!Files.isRegularFile(path)) {
            logger.info("Бінарний файл не знайдено: " + filename);
            return;
        }

        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(path))) {
            List<Student> loadedStudents = readTypedList(ois, Student.class);
            List<Teacher> loadedTeachers = readTypedList(ois, Teacher.class);

            universityService.getStudentRepo().replaceAll(loadedStudents);

            List<Teacher> currentTeachers = universityService.getDataRepository().getData().getTeachers();
            currentTeachers.clear();
            currentTeachers.addAll(loadedTeachers);

            universityService.getEventPublisher().notifyObservers("INFO", "Дані відновлено з BIN.");
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            logger.error("Помилка бінарного імпорту", e);
        }
    }

    public void createZipBackup(String sourceFile, String zipFile) {
        Path sourcePath = resolvePath(sourceFile, "Шлях до вихідного файлу");
        Path zipPath = resolvePath(zipFile, "Шлях до ZIP-архіву");

        try {
            writeBinaryData(sourcePath);
            ensureParentDirectoryExists(zipPath);

            try (OutputStream fos = Files.newOutputStream(zipPath);
                 ZipOutputStream zos = new ZipOutputStream(fos);
                 InputStream fis = Files.newInputStream(sourcePath)) {

                String entryName = sourcePath.getFileName().toString();
                zos.putNextEntry(new ZipEntry(entryName));
                fis.transferTo(zos);
                zos.closeEntry();
            }

            universityService.getEventPublisher().notifyObservers("INFO", "ZIP-архів створено.");
        } catch (IOException e) {
            logger.error("Помилка створення ZIP", e);
        }
    }

    // ЛР 7: Відновлення даних з ZIP-архіву
    public void extractAndImportZipBackup(String zipFile, String destFile) {
        Path zipPath = resolvePath(zipFile, "Шлях до ZIP-архіву");
        Path destPath = resolvePath(destFile, "Шлях для розпакування");

        if (!Files.isRegularFile(zipPath)) {
            logger.info("Архів не знайдено: " + zipFile);
            return;
        }

        boolean extracted = false;
        try (ZipInputStream zis = new ZipInputStream(Files.newInputStream(zipPath))) {
            ZipEntry entry = zis.getNextEntry();
            if (entry == null || entry.isDirectory()) {
                logger.info("ZIP-архів порожній або не містить файлу даних: " + zipFile);
                return;
            }

            ensureParentDirectoryExists(destPath);
            try (OutputStream fos = Files.newOutputStream(destPath)) {
                zis.transferTo(fos);
            }
            zis.closeEntry();
            extracted = true;
        } catch (IOException e) {
            logger.error("Помилка розпакування ZIP", e);
        }

        if (extracted) {
            importDataFromBinary(destPath.toString());
        }
    }

    public void importStudentFromCsvLine(String line) {
        if (line == null || line.isBlank()) {
            return;
        }

        String cleanLine = line.trim().replace("\"", "");
        if (!cleanLine.contains(";")) {
            throw new IllegalArgumentException("Невірний роздільник CSV!");
        }

        String[] parts = cleanLine.split(";", -1);
        if (parts.length < 5) {
            throw new IllegalArgumentException("Недостатньо даних у рядку CSV");
        }

        String id = parts[0].trim().toUpperCase(Locale.ROOT);
        String name = parts[1].trim();
        String facChoice = parts[2].trim().toUpperCase(Locale.ROOT);
        String email = parts[3].trim().toLowerCase(Locale.ROOT);
        String phone = parts[4].trim();

        if (name.isBlank()) {
            throw new IllegalArgumentException("Ім'я студента не може бути порожнім");
        }
        if (!ID_PATTERN.matcher(id).matches()) {
            throw new IllegalArgumentException("Невірний формат ID: " + id);
        }
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw new IllegalArgumentException("Невірний формат Email: " + email);
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            throw new IllegalArgumentException("Невірний формат телефону: " + phone);
        }

        Faculty faculty = switch (facChoice) {
            case "ФЕУ" -> Faculty.ECONOMICS;
            case "ФГТ" -> Faculty.HUMANITARIAN;
            default -> Faculty.IT;
        };

        universityService.addStudent(id, name, faculty);
    }

    private void writeBinaryData(Path path) throws IOException {
        ensureParentDirectoryExists(path);
        try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(path))) {
            oos.writeObject(new ArrayList<>(universityService.getStudentRepo().findAll()));
            oos.writeObject(new ArrayList<>(universityService.getDataRepository().getData().getTeachers()));
        }
    }

    private static <T> List<T> readTypedList(ObjectInputStream ois, Class<T> elementType)
            throws IOException, ClassNotFoundException {
        Object rawObject = ois.readObject();
        if (!(rawObject instanceof List<?>)) {
            throw new ClassCastException("Очікувався список елементів типу " + elementType.getSimpleName());
        }

        List<?> rawList = (List<?>) rawObject;
        List<T> result = new ArrayList<>(rawList.size());
        for (Object item : rawList) {
            if (item == null) {
                continue;
            }
            if (!elementType.isInstance(item)) {
                throw new ClassCastException("Неочікуваний тип елемента: " + item.getClass().getName());
            }
            result.add(elementType.cast(item));
        }
        return result;
    }

    private static Faculty parseFacultyFromText(String rawValue) {
        String normalized = rawValue.trim();
        for (Faculty faculty : Faculty.values()) {
            if (faculty.name().equalsIgnoreCase(normalized)
                    || faculty.getDescription().equalsIgnoreCase(normalized)) {
                return faculty;
            }
        }

        String lower = normalized.toLowerCase(Locale.ROOT);
        if (lower.contains("економ") || lower.contains("феу") || lower.contains("econ")) {
            return Faculty.ECONOMICS;
        }
        if (lower.contains("гуман") || lower.contains("фгт") || lower.contains("human")) {
            return Faculty.HUMANITARIAN;
        }
        return Faculty.IT;
    }

    private static Path resolvePath(String filename, String label) {
        Objects.requireNonNull(filename, label + " не може бути null");
        if (filename.isBlank()) {
            throw new IllegalArgumentException(label + " не може бути порожнім");
        }
        return Path.of(filename.trim());
    }

    private static void ensureParentDirectoryExists(Path path) throws IOException {
        Path parent = path.toAbsolutePath().normalize().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }
}
