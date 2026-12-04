import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lab Task 4: Simulation of Bank Transaction System
 * Several client threads perform random deposits and withdrawals on one account.
 * The balance is an AtomicInteger, so no update is ever lost.
 * At the end, the balance is verified against the sum of all successful transactions.
 */
public class Task4_BankSystem {

    static class BankAccount {
        private final AtomicInteger balance;
        private final AtomicInteger totalDeposited = new AtomicInteger(0);
        private final AtomicInteger totalWithdrawn = new AtomicInteger(0);
        private final AtomicInteger failedWithdrawals = new AtomicInteger(0);

        BankAccount(int openingBalance) {
            this.balance = new AtomicInteger(openingBalance);
        }

        void deposit(int amount) {
            balance.addAndGet(amount);
            totalDeposited.addAndGet(amount);
        }

        // Withdraw only if enough money is available (atomic check-and-update)
        boolean withdraw(int amount) {
            while (true) {
                int current = balance.get();
                if (current < amount) {
                    failedWithdrawals.incrementAndGet();
                    return false; // insufficient funds
                }
                if (balance.compareAndSet(current, current - amount)) {
                    totalWithdrawn.addAndGet(amount);
                    return true;
                }
                // another thread changed the balance, so retry
            }
        }

        int getBalance()            { return balance.get(); }
        int getTotalDeposited()     { return totalDeposited.get(); }
        int getTotalWithdrawn()     { return totalWithdrawn.get(); }
        int getFailedWithdrawals()  { return failedWithdrawals.get(); }
    }

    static class Client extends Thread {
        private final BankAccount account;
        private final int transactions;

        Client(String name, BankAccount account, int transactions) {
            super(name);
            this.account = account;
            this.transactions = transactions;
        }

        @Override
        public void run() {
            ThreadLocalRandom rnd = ThreadLocalRandom.current();
            for (int i = 0; i < transactions; i++) {
                int amount = rnd.nextInt(10, 501); // 10 to 500
                if (rnd.nextBoolean()) {
                    account.deposit(amount);
                } else {
                    account.withdraw(amount);
                }
            }
        }
    }

    public static void main(String[] args) throws InterruptedException {
        final int OPENING_BALANCE = 10_000;
        final int CLIENTS = 5;
        final int TRANSACTIONS_PER_CLIENT = 1_000;

        BankAccount account = new BankAccount(OPENING_BALANCE);
        Client[] clients = new Client[CLIENTS];
        for (int i = 0; i < CLIENTS; i++) {
            clients[i] = new Client("Client-" + (i + 1), account,
                    TRANSACTIONS_PER_CLIENT);
        }

        System.out.println("Opening balance : " + OPENING_BALANCE);
        for (Client c : clients) c.start();
        for (Client c : clients) c.join();

        int expected = OPENING_BALANCE + account.getTotalDeposited()
                - account.getTotalWithdrawn();

        System.out.println("Total deposited : " + account.getTotalDeposited());
        System.out.println("Total withdrawn : " + account.getTotalWithdrawn());
        System.out.println("Failed withdrawals (insufficient funds): "
                + account.getFailedWithdrawals());
        System.out.println("Expected balance: " + expected);
        System.out.println("Actual balance  : " + account.getBalance());
        System.out.println(expected == account.getBalance()
                ? "RESULT: Balance is accurate (thread-safe)."
                : "RESULT: Mismatch! Balance is NOT thread-safe.");
    }
}
