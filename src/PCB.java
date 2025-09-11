public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    private final UserlandProcess ulp;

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
        do {
            ulp.stop();
        } while (!ulp.isStopped());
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
