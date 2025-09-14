package edu.icesi.so.monitor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class SleepingMonitorSimulation {
    // Capacity of corridor chairs
    private static final int WAITING_CHAIRS = 3;

    // Semaphores and mutexes
    private final Semaphore monitorSleeping = new Semaphore(0);
    private final Semaphore chairMutex = new Semaphore(1);

    private final Map<Integer, Semaphore> studentDone = new ConcurrentHashMap<>();

    // FIFO queue for waiting students (ids)
    private final Queue<Integer> queue = new ArrayDeque<>();

    private final int studentCount;

    private volatile boolean running = true;

    private final List<Thread> studentThreads = new ArrayList<>();
    private Thread monitorThread;

    public SleepingMonitorSimulation(int studentCount) {
        if (studentCount <= 0)
            throw new IllegalArgumentException("students must be > 0");
        this.studentCount = studentCount;
    }

    public void start() {
        // Start monitor
        monitorThread = new Thread(this::monitorLoop, "Monitor");
        monitorThread.start();
        // Start students
        for (int i = 1; i <= studentCount; i++) {
            final int id = i;
            Thread t = new Thread(() -> studentLoop(id), "Student-" + id);
            t.start();
            studentThreads.add(t);
        }
        log("Simulation started with %d students and %d waiting chairs", studentCount, WAITING_CHAIRS);
    }

    public void stop() throws InterruptedException {
        running = false;
        // Wake monitor so it can exit if sleeping
        monitorSleeping.release();
        if (monitorThread != null) {
            monitorThread.join(3000);
        }
        for (Thread t : studentThreads) {
            t.join(1000);
        }
        log("Simulation stopped");
    }

    private void studentLoop(int id) {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        while (running) {
            // Simulate coding time
            sleepQuiet(rnd.nextInt(500, 1500));

            // Arrive to seek help
            boolean gotChair = false;
            try {
                chairMutex.acquire();
                if (queue.size() < WAITING_CHAIRS) {
                    queue.add(id);
                    gotChair = true;
                    log("Student %d sits in corridor. Queue=%s", id, queue);
                    // If monitor is sleeping (no one being helped and first in queue), wake up
                    monitorSleeping.release();
                } else {
                    log("Student %d finds corridor full and leaves to code", id);
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                return;
            } finally {
                chairMutex.release();
            }

            if (!gotChair)
                continue; // go back to code and retry later

            // Block until my personal session is complete
            Semaphore myDone = studentDone.computeIfAbsent(id, k -> new Semaphore(0));
            try {
                while (running) {
                    if (myDone.tryAcquire(200, TimeUnit.MILLISECONDS))
                        break;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    private void monitorLoop() {
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        while (running) {
            try {
                chairMutex.acquire();
                Integer next = queue.poll();
                chairMutex.release();

                if (next == null) {
                    // Sleep until a student arrives or stop() wakes
                    log("Monitor sleeps");
                    monitorSleeping.acquire();
                    continue;
                }

                // Help this student
                log("Monitor starts helping Student %d", next);
                sleepQuiet(rnd.nextInt(800, 1800));
                log("Monitor finished helping Student %d", next);
                // Release only the selected student's semaphore
                studentDone.computeIfAbsent(next, k -> new Semaphore(0)).release();
                // Loop to pick next student
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
        log("Monitor exits");
    }

    private static void sleepQuiet(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    private static void log(String fmt, Object... args) {
        System.out.printf("[%s] %s%n", LocalTime.now().format(FMT), String.format(fmt, args));
    }
}