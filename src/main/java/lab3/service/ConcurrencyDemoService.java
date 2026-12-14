package lab3.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ConcurrencyDemoService {
    private static final int WORKER_COUNT = 3;
    private static final int ITERATIONS_PER_THREAD = 10_000;
    private static final int QUEUE_CAPACITY = 3;
    private static final int TASKS_COUNT = 5;
    private static final long PRODUCER_DELAY_MS = 100L;
    private static final long CONSUMER_DELAY_MS = 200L;

    public void demoRaceConditionAndSync() {
        System.out.println("\n--- ДЕМОНСТРАЦІЯ RACE CONDITION ТА СИНХРОНІЗАЦІЇ ---");

        CounterState state = new CounterState();
        int expected = WORKER_COUNT * ITERATIONS_PER_THREAD;

        runWorkers("unsync-worker", () -> {
            for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                state.unsync++;
            }
        });

        runWorkers("sync-worker", () -> {
            for (int i = 0; i < ITERATIONS_PER_THREAD; i++) {
                synchronized (state.lock) {
                    state.sync++;
                }
            }
        });

        int lostUpdates = expected - state.unsync;
        String unsyncStatus = lostUpdates > 0
                ? "(втрачено " + lostUpdates + " оновлень)"
                : "(цього разу втрат не зафіксовано)";
        String syncStatus = state.sync == expected
                ? "(дані цілі)"
                : "(виконання перервано)";

        System.out.println("Очікуване значення лічильника: " + expected);
        System.out.println("Без синхронізації (Race Condition): " + state.unsync + " " + unsyncStatus);
        System.out.println("З блоком synchronized: " + state.sync + " " + syncStatus);
    }

    public void demoProducerConsumer() {
        System.out.println("\n--- ДЕМОНСТРАЦІЯ ВИРОБНИК-СПОЖИВАЧ ---");
        BlockingQueue<String> queue = new LinkedBlockingQueue<>(QUEUE_CAPACITY);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= TASKS_COUNT; i++) {
                    System.out.println("[Виробник] Створює завдання " + i);
                    queue.put("Завдання-" + i);
                    Thread.sleep(PRODUCER_DELAY_MS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= TASKS_COUNT; i++) {
                    String task = queue.take();
                    System.out.println("[Споживач] Обробляє " + task);
                    Thread.sleep(CONSUMER_DELAY_MS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "consumer");

        producer.start();
        consumer.start();
        joinAll(List.of(producer, consumer));
    }

    private static void runWorkers(String namePrefix, Runnable task) {
        List<Thread> workers = new ArrayList<>(WORKER_COUNT);
        for (int i = 1; i <= WORKER_COUNT; i++) {
            workers.add(new Thread(task, namePrefix + "-" + i));
        }
        for (Thread worker : workers) {
            worker.start();
        }
        joinAll(workers);
    }

    private static void joinAll(List<Thread> threads) {
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                interruptAll(threads);
                return;
            }
        }
    }

    private static void interruptAll(List<Thread> threads) {
        for (Thread thread : threads) {
            thread.interrupt();
        }
    }

    private static final class CounterState {
        private final Object lock = new Object();
        private int unsync = 0;
        private int sync = 0;
    }
}
