/**
 * Lab Task 2: Thread Synchronization
 * Three threads increment a shared counter 100 times each.
 * Using synchronized, the final value is always 300.
 * A second demo (100,000 increments each) shows the race condition
 * that happens WITHOUT synchronization.
 */
public class Task2_Synchronization {

    // Shared resource WITHOUT synchronization (not thread-safe)
    static class UnsafeCounter {
        private int count = 0;

        public void increment() {
            // count++ is really three steps: read -> add -> write (not atomic).
            // Thread.yield() widens the gap so the race is easy to observe.
            int temp = count;
            Thread.yield();
            count = temp + 1;
        }

        public int getCount() {
            return count;
        }
    }

    // Shared resource WITH synchronization (thread-safe)
    static class SafeCounter {
        private int count = 0;

        public synchronized void increment() {
            count++;
        }

        public synchronized int getCount() {
            return count;
        }
    }

    // A worker that calls a given action 'times' times
    static Thread makeWorker(String name, int times, Runnable action) {
        return new Thread(() -> {
            for (int i = 0; i < times; i++) {
                action.run();
            }
        }, name);
    }

    static void runThreeThreads(int times, Runnable action)
            throws InterruptedException {
        Thread t1 = makeWorker("T1", times, action);
        Thread t2 = makeWorker("T2", times, action);
        Thread t3 = makeWorker("T3", times, action);
        t1.start();
        t2.start();
        t3.start();
        t1.join();
        t2.join();
        t3.join();
    }

    public static void main(String[] args) throws InterruptedException {
        // ---- Main task: 3 threads x 100 increments, synchronized ----
        SafeCounter counter = new SafeCounter();
        runThreeThreads(100, counter::increment);
        System.out.println("=== Task 2: synchronized counter (3 threads x 100) ===");
        System.out.println("Expected: 300");
        System.out.println("Actual  : " + counter.getCount());

        // ---- Demo: race condition without synchronization ----
        int big = 10_000;
        UnsafeCounter unsafe = new UnsafeCounter();
        runThreeThreads(big, unsafe::increment);

        SafeCounter safe = new SafeCounter();
        runThreeThreads(big, safe::increment);

        System.out.println();
        System.out.println("=== Demo: 3 threads x " + big + " increments ===");
        System.out.println("Expected          : " + (3 * big));
        System.out.println("Without synchronized: " + unsafe.getCount()
                + "  (race condition, usually less)");
        System.out.println("With synchronized   : " + safe.getCount());
    }
}
