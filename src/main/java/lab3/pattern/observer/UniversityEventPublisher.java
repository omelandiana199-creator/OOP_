package lab3.pattern.observer;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

public class UniversityEventPublisher {
    private final CopyOnWriteArrayList<EventObserver> observers = new CopyOnWriteArrayList<>();

    public void subscribe(EventObserver observer) {
        Objects.requireNonNull(observer, "Спостерігач не може бути null");
        observers.addIfAbsent(observer);
    }

    public void unsubscribe(EventObserver observer) {
        if (observer == null) {
            return;
        }
        observers.remove(observer);
    }

    public void notifyObservers(String eventType, String message) {
        for (EventObserver observer : observers) {
            notifySafely(observer, eventType, message);
        }
    }

    private void notifySafely(EventObserver observer, String eventType, String message) {
        try {
            observer.onEvent(eventType, message);
        } catch (RuntimeException e) {
            String observerName = observer.getClass().getSimpleName();
            if (observerName.isEmpty()) {
                observerName = observer.getClass().getName();
            }
            System.err.printf(
                    "Помилка в спостерігачі %s під час обробки події [%s]: %s%n",
                    observerName, eventType, e.getMessage()
            );
        }
    }
}
