package os_simulator;

import java.util.concurrent.Semaphore;

public abstract class Process implements Runnable {
    private final Thread thread;
    private final Semaphore semaphore;
    private boolean quantumExpired;

    public Process() {
        semaphore = new Semaphore(0);
        thread = new Thread(this);
        thread.start();
    }

    public void requestStop() {
        quantumExpired = true;
    }

    public abstract void main();

    public boolean isStopped() {
//        return semaphore.availablePermits() == 0;
        return thread.getState() == Thread.State.WAITING;
    }

    public boolean isDone() {
        return !thread.isAlive();
    }

    public void start() {
        semaphore.release();
    }

    public void stop() {
        if (isStopped()) {
            return; // make idempotent
        }
        semaphore.acquireUninterruptibly();
    }

    @Override
    public void run() { // This is called by the Thread - NEVER CALL THIS!!!
        semaphore.acquireUninterruptibly();
        main();
    }

    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
            OS.SwitchProcess();
        }
    }

    public int availablePermits() {
        return semaphore.availablePermits();
    }

    public void setThreadName(String name) {
        thread.setName(name);
    }
}
