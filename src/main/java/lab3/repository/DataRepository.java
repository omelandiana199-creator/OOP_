package lab3.repository;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

public class DataRepository {
    private static final String TEMP_FILE_PREFIX = "university-data-";
    private static final String TEMP_FILE_SUFFIX = ".tmp";

    private final Path filePath;
    private final Gson gson;
    private final UniversityData data;

    public DataRepository(String fileName) {
        Objects.requireNonNull(fileName, "Ім'я файлу не може бути null");
        if (fileName.isBlank()) {
            throw new IllegalArgumentException("Ім'я файлу не може бути порожнім");
        }

        this.filePath = Path.of(fileName.trim()).toAbsolutePath().normalize();
        this.gson = new GsonBuilder().setPrettyPrinting().create();
        this.data = loadData();
    }

    public UniversityData getData() {
        return data;
    }

    public void saveData() {
        Path tempFile = null;
        boolean moved = false;
        try {
            Path parentDir = filePath.getParent();
            if (parentDir != null) {
                Files.createDirectories(parentDir);
            }

            String json = gson.toJson(data);
            tempFile = (parentDir != null)
                    ? Files.createTempFile(parentDir, TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX)
                    : Files.createTempFile(TEMP_FILE_PREFIX, TEMP_FILE_SUFFIX);

            Files.writeString(tempFile, json, StandardCharsets.UTF_8);
            moveAtomicallyOrReplace(tempFile, filePath);
            moved = true;
        } catch (IOException e) {
            throw new UncheckedIOException("Помилка збереження бази даних у файл: " + filePath, e);
        } finally {
            if (!moved) {
                deleteQuietly(tempFile);
            }
        }
    }

    private UniversityData loadData() {
        if (!Files.isRegularFile(filePath)) {
            return new UniversityData();
        }

        try {
            String json = Files.readString(filePath, StandardCharsets.UTF_8);
            if (json.isBlank()) {
                return new UniversityData();
            }

            UniversityData loadedData = gson.fromJson(json, UniversityData.class);
            return loadedData != null ? loadedData : new UniversityData();
        } catch (IOException | JsonParseException e) {
            System.err.println("Помилка завантаження даних (" + e.getMessage() + "). Створюється нова база.");
            return new UniversityData();
        }
    }

    private static void moveAtomicallyOrReplace(Path source, Path target) throws IOException {
        try {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static void deleteQuietly(Path path) {
        if (path == null) {
            return;
        }
        try {
            Files.deleteIfExists(path);
        } catch (IOException ignored) {
            // Ігноруємо збій очищення тимчасового файлу, щоб не загубити основний виняток
        }
    }
}
