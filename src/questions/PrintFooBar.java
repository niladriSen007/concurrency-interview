package questions;

// Need to know more about Thread.yield()
// Need to learn CyclicBarrier

import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicBoolean;

// "foo" needs to be printed brfore "bar"
// they needs to be created/printer by 2 different threads
class FooBarNaive {

    private final int n;
    private AtomicBoolean fooTurn = new AtomicBoolean(true);

    public FooBarNaive(int n) {
        this.n = n;
    }

    public void printFoo(Runnable printFoo) {
        for (int i = 0; i < n; i++) {
            while (!fooTurn.get()) {} // Unnecessarily wasting cpu
            printFoo.run();
            fooTurn.set(false);
        }
    }

    public void printBar(Runnable printBar) {
        for (int i = 0; i < n; i++) {
            while (fooTurn.get()) {}
            printBar.run();
            fooTurn.set(true);
        }
    }
}

class FooBraSemaphore {

    private final int n;
    private final Semaphore fooSemaphore = new Semaphore(1);
    private final Semaphore barSemaphore = new Semaphore(0);

    public FooBraSemaphore(int n) {
        this.n = n;
    }

    public void printFoo(Runnable printFoo)  {
        try{
            for (int i = 0; i < n; i++) {
                fooSemaphore.acquire();
                printFoo.run();
                barSemaphore.release();
            }
        } catch (InterruptedException e) {}
    }

    public void printBar(Runnable printBar)  {
        try {
            for (int i = 0; i < n; i++) {
                barSemaphore.acquire();
                printBar.run();
                Thread.sleep(1000);
                fooSemaphore.release();
            }
        } catch (InterruptedException e) {}
    }
}

class PrintFooBar {

    public static void main(String[] args) throws InterruptedException {
        FooBarNaive fb = new FooBarNaive(5);
        FooBraSemaphore fbs = new FooBraSemaphore(5);
        Thread fooThread = new Thread(() -> {
            fbs.printFoo(() -> System.out.print("foo")); // call this function inside the run method of "fooThread"
        });
        Thread barThread = new Thread(() -> {
            fbs.printBar(() -> System.out.println("bar")); // call this function inside the run method of "barThread"
        });

        fooThread.start();
        barThread.start();

        fooThread.join();
        barThread.join();
    }
}
