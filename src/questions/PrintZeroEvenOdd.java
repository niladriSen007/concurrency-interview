package questions;

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

class ZeroEvenOddNaive {

    private final int n;
    private final AtomicInteger state = new AtomicInteger(0);

    public ZeroEvenOddNaive(int n) {
        this.n = n;
    }

    public void printZero(Runnable printZero) {
        for (int i = 0; i < n; i++) {
            while (state.get() != 0) {}
            printZero.run();
            state.incrementAndGet();
        }
    }

    public void printOdd(Runnable printOdd) {
        for (int i = 0; i < n; i++) {
            while (state.get() != 1) {}
            printOdd.run();
            state.set(2);
        }
    }

    public void printEven(Runnable printEven) {
        try {
            for (int i = 0; i < n; i++) {
                while (state.get() != 2) {}
                printEven.run();
                Thread.sleep(1000);
                state.set(0);
            }
        } catch (InterruptedException e) {}
    }
}

class ZeroEvenOddSemaphore {

    private final int n;
    private final Semaphore zeroSemaphore = new Semaphore(1);
    private final Semaphore oddSemaphore = new Semaphore(0);
    private final Semaphore evenSemaphore = new Semaphore(0);

    public ZeroEvenOddSemaphore(int n) {
        this.n = n;
    }

    public void printZero(Runnable printZero) {
        try {
            for (int i = 0; i < n; i++) {
                zeroSemaphore.acquire();
                printZero.run();
                oddSemaphore.release();
            }
        } catch (InterruptedException e) {}
    }

    public void printOdd(Runnable printOdd) {
        try {
            for (int i = 0; i < n; i++) {
                oddSemaphore.acquire();
                printOdd.run();
                evenSemaphore.release();
            }
        } catch (InterruptedException e) {}
    }

    public void printEven(Runnable printEven) {
        try {
            for (int i = 0; i < n; i++) {
                evenSemaphore.acquire();
                printEven.run();
                Thread.sleep(1000);
                zeroSemaphore.release();
            }
        } catch (InterruptedException e) {}
    }
}

class PrintZeroEvenOdd {

    public static void main(String[] args) throws InterruptedException {
        ZeroEvenOddNaive zoe = new ZeroEvenOddNaive(5);
        ZeroEvenOddSemaphore zoes = new ZeroEvenOddSemaphore(5);
        Thread zeroThread = new Thread(() -> {
            zoes.printZero(() -> System.out.print("zero_"));
        });
        Thread oddThread = new Thread(() -> {
            zoes.printOdd(() -> System.out.print("odd_"));
        });
        Thread evenThread = new Thread(() -> {
            zoes.printEven(() -> System.out.println("even"));
        });

        zeroThread.start();
        oddThread.start();
        evenThread.start();

        zeroThread.join();
        oddThread.join();
        evenThread.join();
    }
}
