import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Lab Task 3: Concurrent Data Structures
 * Part A: CopyOnWriteArrayList - writers add items while readers iterate.
 * Part B: ConcurrentHashMap    - many threads update word counts at once.
 * No explicit synchronized blocks are used.
 */
public class Task3_ConcurrentDataStructures {

    static void partA() throws InterruptedException {
        System.out.println("=== Part A: CopyOnWriteArrayList ===");
        List<String> sharedList = new CopyOnWriteArrayList<>();

        // 3 writer threads, each adds 5 items
        Thread[] writers = new Thread[3];
        for (int w = 0; w < writers.length; w++) {
            final int id = w + 1;
            writers[w] = new Thread(() -> {
                for (int i = 1; i <= 5; i++) {
                    sharedList.add("Writer" + id + "-Item" + i);
                    sleep(20);
                }
            }, "Writer-" + id);
        }

        // 2 reader threads, each iterates the list while it is being modified
        Thread[] readers = new Thread[2];
        for (int r = 0; r < readers.length; r++) {
            final int id = r + 1;
            readers[r] = new Thread(() -> {
                for (int pass = 1; pass <= 5; pass++) {
                    int count = 0;
                    for (String item : sharedList) { // safe: iterates a snapshot
                        count++;
                    }
                    System.out.println("Reader" + id + " pass " + pass
                            + " saw " + count + " items");
                    sleep(25);
                }
            }, "Reader-" + id);
        }

        for (Thread t : writers) t.start();
        for (Thread t : readers) t.start();
        for (Thread t : writers) t.join();
        for (Thread t : readers) t.join();

        System.out.println("Final list size: " + sharedList.size()
                + " (expected 15)");
        System.out.println("Final list     : " + sharedList);
    }

    static void partB() throws InterruptedException {
        System.out.println();
        System.out.println("=== Part B: ConcurrentHashMap ===");
        Map<String, Integer> wordCount = new ConcurrentHashMap<>();
        String[] words = {"java", "thread", "lock", "java", "thread", "java"};

        // 4 threads, each counts the same 6 words 100 times
        Thread[] workers = new Thread[4];
        for (int w = 0; w < workers.length; w++) {
            workers[w] = new Thread(() -> {
                for (int round = 0; round < 100; round++) {
                    for (String word : words) {
                        wordCount.merge(word, 1, Integer::sum); // atomic update
                    }
                }
            }, "Worker-" + (w + 1));
        }

        for (Thread t : workers) t.start();
        for (Thread t : workers) t.join();

        // java: 3*100*4 = 1200, thread: 2*100*4 = 800, lock: 1*100*4 = 400
        System.out.println("java   = " + wordCount.get("java") + " (expected 1200)");
        System.out.println("thread = " + wordCount.get("thread") + " (expected 800)");
        System.out.println("lock   = " + wordCount.get("lock") + " (expected 400)");
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        partA();
        partB();
    }
}
