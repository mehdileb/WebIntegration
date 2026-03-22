import java.util.LinkedList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

public class Main {

    /* =========================
       EXERCICE 1
       ========================= */

    static class Numbers implements Runnable {
        public void run() {
            for (int i = 1; i <= 10; i++) {
                System.out.println(Thread.currentThread().getName() + " -> " + i);
            }
        }
    }

    static class Letters implements Runnable {
        public void run() {
            for (char c = 'a'; c <= 'z'; c++) {
                System.out.println(Thread.currentThread().getName() + " -> " + c);
            }
        }
    }

    /* =========================
       EXERCICE 2
       ========================= */

    static class Account {
        private int balance = 1000;

        public synchronized void withdraw(int amount) {
            if (balance >= amount) {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                }
                balance -= amount;
                System.out.println(Thread.currentThread().getName()
                        + " withdrew 10. Balance = " + balance);
            } else {
                System.out.println("Not enough money");
            }
        }
    }

    static class AccountJob implements Runnable {
        private Account account;

        public AccountJob(Account account) {
            this.account = account;
        }

        public void run() {
            for (int i = 0; i < 30; i++) {
                account.withdraw(10);
            }
        }
    }

    /* =========================
       EXERCICE 3
       ========================= */

    static class Buffer {
        private LinkedList<Integer> list = new LinkedList<>();
        private int capacity;

        public Buffer(int capacity) {
            this.capacity = capacity;
        }

        public synchronized void put(int value) throws InterruptedException {
            while (list.size() == capacity) {
                wait();
            }
            list.add(value);
            notifyAll();
        }

        public synchronized int take() throws InterruptedException {
            while (list.isEmpty()) {
                wait();
            }
            int value = list.removeFirst();
            notifyAll();
            return value;
        }
    }

    static class Producer implements Runnable {
        private Buffer buffer;

        public Producer(Buffer buffer) {
            this.buffer = buffer;
        }

        public void run() {
            for (int i = 0; i < 10; i++) {
                try {
                    buffer.put(i);
                    System.out.println("Produced " + i);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    static class Consumer implements Runnable {
        private Buffer buffer;

        public Consumer(Buffer buffer) {
            this.buffer = buffer;
        }

        public void run() {
            for (int i = 0; i < 10; i++) {
                try {
                    int value = buffer.take();
                    System.out.println("Consumed " + value);
                } catch (InterruptedException e) {
                }
            }
        }
    }

    /* =========================
       EXERCICE 6
       ========================= */

    static class RootTask implements Callable<String> {
        private int start;
        private int end;

        public RootTask(int start, int end) {
            this.start = start;
            this.end = end;
        }

        public String call() {
            for (int i = start; i <= end; i++) {
                Math.sqrt(i);
            }
            return "Block " + start + " to " + end + " done";
        }
    }

    /* =========================
       MAIN UNIQUE
       ========================= */

    public static void main(String[] args) throws Exception {

        // ===== Exercice 1 =====
        System.out.println("=== Exercice 1 ===");

        // Q1 Séquentiel
        for (int i = 1; i <= 10; i++)
            System.out.println(i);
        for (char c = 'a'; c <= 'z'; c++)
            System.out.println(c);

        // Q2 Concurrent
        Thread t1 = new Thread(new Numbers(), "Numbers");
        Thread t2 = new Thread(new Letters(), "Letters");
        t1.start();
        t2.start();
        t1.join();
        t2.join();

        // ===== Exercice 2 =====
        System.out.println("\n=== Exercice 2 ===");

        Account account = new Account();
        Runnable job = new AccountJob(account);

        Thread ahmed = new Thread(job, "Ahmed");
        Thread fatima = new Thread(job, "Fatima");

        ahmed.start();
        fatima.start();

        ahmed.join();
        fatima.join();

        // ===== Exercice 3 =====
        System.out.println("\n=== Exercice 3 ===");

        Buffer buffer = new Buffer(5);

        Thread producer = new Thread(new Producer(buffer));
        Thread consumer = new Thread(new Consumer(buffer));

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        // ===== Exercice 6 =====
        System.out.println("\n=== Exercice 6 ===");

        long startTime = System.currentTimeMillis();

        for (int i = 0; i <= 5000; i++)
            Math.sqrt(i);

        long endTime = System.currentTimeMillis();
        System.out.println("Sequential time: " + (endTime - startTime) + " ms");

        ExecutorService executor = Executors.newFixedThreadPool(5);
        List<Future<String>> futures = new ArrayList<>();

        for (int i = 0; i <= 5000; i += 100) {
            futures.add(executor.submit(new RootTask(i, i + 99)));
        }

        for (Future<String> f : futures) {
            System.out.println(f.get());
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        System.out.println("Program finished.");
    }
}