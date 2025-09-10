import java.util.concurrent.Semaphore;

public abstract class Process implements Runnable {
    public final Thread thread; // todo: change back to private
    protected final Semaphore semaphore; // todo: change back to private
    protected boolean quantumExpired; // todo: change back to private

    public Process() {
        semaphore = new Semaphore(0, true);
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

    @Override
    public void run() { // This is called by the Thread - NEVER CALL THIS!!!
        semaphore.acquireUninterruptibly();
        main();
    }

    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
            OS.switchProcess();
        }
    }

    protected static int stops;
}
