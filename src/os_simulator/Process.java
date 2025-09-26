package os_simulator;

import os_simulator.userprograms.RealtimeProcess;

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
        return semaphore.availablePermits() == 0;
    }

    public boolean isDone() {
        return !thread.isAlive();
    }

    public void start() {
        semaphore.release();
    }

    public void stop() {
        semaphore.acquireUninterruptibly();
    }

    public boolean finishedConstructing = false;

    @Override
    public void run() { // This is called by the Thread - NEVER CALL THIS!!!
        finishedConstructing = true;
        semaphore.acquireUninterruptibly();
        main();
    }

    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
            OS.switchProcess();
        }
    }

    public int availablePermits() {
        return semaphore.availablePermits();
    }
}
