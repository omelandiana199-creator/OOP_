package lab3.pattern.observer;

import lab3.service.LoggerService;

import java.util.Locale;
import java.util.Objects;

public class FileLoggingObserver implements EventObserver {
    private static final String LOG_FORMAT = "[%s] %s";
    private static final String DEFAULT_EVENT_TYPE = "UNKNOWN";
    private static final String DEFAULT_MESSAGE = "(повідомлення відсутнє)";

    private final LoggerService loggerService;

    public FileLoggingObserver() {
        this(LoggerService.getInstance());
    }

    FileLoggingObserver(LoggerService loggerService) {
        this.loggerService = Objects.requireNonNull(loggerService, "LoggerService не може бути null");
    }

    @Override
    public void onEvent(String eventType, String message) {
        String safeEventType = (eventType == null || eventType.isBlank())
                ? DEFAULT_EVENT_TYPE
                : eventType.trim().toUpperCase(Locale.ROOT);
        String safeMessage = (message == null || message.isBlank())
                ? DEFAULT_MESSAGE
                : message;

        String formattedMessage = String.format(LOG_FORMAT, safeEventType, safeMessage);
        loggerService.info(formattedMessage);
    }
}
