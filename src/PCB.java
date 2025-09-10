public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    public final UserlandProcess ulp; // todo: change back to private

    PCB(UserlandProcess up, OS.PriorityType priority) {
        pid = nextPid++;
        this.ulp = up;
    }

    public String getName() {
        return null;
    }

    OS.PriorityType getPriority() {
        return priority;
    }

    public void requestStop() {
        ulp.requestStop();
    }

    /* calls UserLandProcess’ stop. Loops with Thread.sleep() until ulp.isStopped() is true.  */
    public void stop() {
        System.out.printf("[%s (PCB)] Stops before nap: %d\n", ulp.getClass().getSimpleName(), ++Process.stops);

        System.out.printf("[%s (PCB)] Permits (before): %d\n", ulp.getClass().getName(), ulp.semaphore.availablePermits());
        // consume permits and wait for process to cooperate
        do {
            ulp.stop(); // should be a gap in code execution here!
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
            }
        } while (!ulp.isStopped());
        System.out.printf("[%s (PCB)] Permits (after): %d\n", ulp.getClass().getName(), ulp.semaphore.availablePermits());

        System.out.printf("[%s (PCB)] Stops after nap: %d\n", ulp.getClass().getSimpleName(), Process.stops);
    }

    public boolean isDone() { /* calls userlandprocess’ isDone() */
        return ulp.isDone();
    }

    void start() { /* calls userlandprocess’ start() */
        ulp.start();
    }

    public void setPriority(OS.PriorityType newPriority) {
        priority = newPriority;
    }
}
