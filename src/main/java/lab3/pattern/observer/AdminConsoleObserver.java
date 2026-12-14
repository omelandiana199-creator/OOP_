package lab3.pattern.observer;

import java.util.Locale;

public class AdminConsoleObserver implements EventObserver {
    private static final String EVENT_URGENT = "URGENT";
    private static final String EVENT_ERROR = "ERROR";
    private static final String ALERT_PREFIX = "Спостерігач: Увага! ";
    private static final String DEFAULT_MESSAGE = "(повідомлення відсутнє)";

    @Override
    public void onEvent(String eventType, String message) {
        if (eventType == null) {
            return;
        }

        String normalizedType = eventType.trim().toUpperCase(Locale.ROOT);
        if (isCriticalEvent(normalizedType)) {
            String safeMessage = (message == null || message.isBlank()) ? DEFAULT_MESSAGE : message;
            System.err.println(ALERT_PREFIX + "[" + normalizedType + "] " + safeMessage);
        }
    }

    private boolean isCriticalEvent(String normalizedType) {
        return EVENT_URGENT.equals(normalizedType) || EVENT_ERROR.equals(normalizedType);
    }
}
