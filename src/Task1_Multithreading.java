/**
 * Lab Task 1: Introduction to Multithreading
 * Thread 1 (Runnable)      -> prints numbers 1 to 10
 * Thread 2 (extends Thread) -> prints squares of numbers 1 to 10
 */
public class Task1_Multithreading {

    // Way 1: implementing the Runnable interface
    static class NumberPrinter implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Numbers] " + i);
                pause(100);
            }
        }
    }

    // Way 2: extending the Thread class
    static class SquarePrinter extends Thread {
        public SquarePrinter(String name) {
            super(name);
        }

        @Override
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println("[Squares] " + i + "^2 = " + (i * i));
                pause(100);
            }
        }
    }

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Thread numbersThread = new Thread(new NumberPrinter(), "NumbersThread");
        Thread squaresThread = new SquarePrinter("SquaresThread");

        System.out.println("Starting both threads...");
        numbersThread.start();
        squaresThread.start();

        // wait for both threads to finish before main ends
        numbersThread.join();
        squaresThread.join();

        System.out.println("Both threads finished.");
    }
}
