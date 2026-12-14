package lab3.service;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggerService {
    private static final int MAX_LINES = 50;
    private static final String LOG_FILE_PREFIX = "app_log_";
    private static final String LOG_FILE_SUFFIX = ".txt";
    private static final String LOG_FILE_GLOB = "app_log_*.txt";
    private static final DateTimeFormatter FILE_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");
    private static final DateTimeFormatter LOG_TIMESTAMP_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    // Потокостійкий Singleton
    private static volatile LoggerService instance;

    private final Object logLock = new Object();
    private final Path logDir;
    private Path currentLogFile;
    private int lineCount = 0;

    private LoggerService() {
        logDir = Path.of("logs").normalize();
        try {
            // NIO.2: Створення директорії, якщо її немає
            if (!Files.exists(logDir)) {
                Files.createDirectories(logDir);
            }
            createNewLogFile();
        } catch (IOException e) {
            System.err.println("Помилка ініціалізації логера: " + e.getMessage());
        }
    }

    public static LoggerService getInstance() {
        if (instance == null) {
            synchronized (LoggerService.class) {
                if (instance == null) {
                    instance = new LoggerService();
                }
            }
        }
        return instance;
    }

    private void createNewLogFile() throws IOException {
        Files.createDirectories(logDir);
        String timestamp = LocalDateTime.now().format(FILE_TIMESTAMP_FORMATTER);
        int suffix = 0;

        while (true) {
            String fileName = suffix == 0
                    ? LOG_FILE_PREFIX + timestamp + LOG_FILE_SUFFIX
                    : LOG_FILE_PREFIX + timestamp + "_" + suffix + LOG_FILE_SUFFIX;
            Path candidate = logDir.resolve(fileName);
            try {
                currentLogFile = Files.createFile(candidate);
                lineCount = 0;
                return;
            } catch (FileAlreadyExistsException e) {
                suffix++;
            }
        }
    }

    private void writeLog(String level, String message) {
        synchronized (logLock) {
            if (currentLogFile == null) {
                return;
            }

            String timestamp = LocalDateTime.now().format(LOG_TIMESTAMP_FORMATTER);
            String safeMessage = message != null ? message : "";
            String logEntry = String.format("[%s] %s: %s", timestamp, level, safeMessage);

            // Буферизований потік запису
            try (BufferedWriter writer = Files.newBufferedWriter(
                    currentLogFile,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND)) {
                writer.write(logEntry);
                writer.newLine();
            } catch (IOException e) {
                System.err.println("Помилка запису логу: " + e.getMessage());
                return;
            }

            lineCount++;

            // Ротація логів
            if (lineCount >= MAX_LINES) {
                try {
                    createNewLogFile();
                } catch (IOException e) {
                    System.err.println("Помилка ротації логу: " + e.getMessage());
                }
            }
        }
    }

    public void info(String message) {
        writeLog("INFO", message);
    }

    public void error(String message, Exception e) {
        String safeMessage = message != null ? message : "";
        if (e == null) {
            writeLog("ERROR", safeMessage);
            return;
        }

        String details = e.getMessage() != null && !e.getMessage().isBlank()
                ? e.getClass().getSimpleName() + ": " + e.getMessage()
                : e.getClass().getSimpleName();
        writeLog("ERROR", safeMessage + " | " + details);
    }

    // NIO.2: Перевірка розміру та видалення застарілих файлів
    public void cleanOldLogs() {
        synchronized (logLock) {
            if (!Files.isDirectory(logDir)) {
                System.out.println("Директорія логів відсутня.");
                return;
            }

            try (DirectoryStream<Path> stream = Files.newDirectoryStream(logDir, LOG_FILE_GLOB)) {
                for (Path entry : stream) {
                    if (!entry.equals(currentLogFile)) {
                        long size = Files.size(entry);
                        if (Files.deleteIfExists(entry)) {
                            System.out.println("Видалено старий лог: " + entry.getFileName() + " (Розмір: " + size + " байт)");
                        }
                    }
                }
                System.out.println("Очищення логів завершено.");
            } catch (IOException e) {
                error("Помилка очищення логів", e);
            }
        }
    }
}
