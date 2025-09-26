package os_simulator;

public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    private final UserlandProcess ulp;
    public long wakeTime;

    private int timeouts = 0;

    public boolean incrementTimeouts() {
        timeouts++;
        earlySwitches = 0;
        if (timeouts >= 5) {
            timeouts = 0;
            return true;
        }
        return false;
    }

    private int earlySwitches = 0;

    public boolean incrementEarlySwitches() {
        earlySwitches++;
        timeouts = 0;
        if (earlySwitches >= 5) {
            earlySwitches = 0;
            return true;
        }
        return false;
    }

    public PCB(UserlandProcess up, OS.PriorityType priority) {
        pid = nextPid++;
        this.ulp = up;
        this.priority = priority;
    }

    public String getName() {
        return ulp.getClass().getSimpleName(); // todo: change back to null return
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
            try {
                Thread.sleep(5);
            } catch (Exception ignored) {
            }
        } while (!ulp.isStopped());
    }

    public boolean isDone() { /* calls userlandprocess’ isDone() */
        return ulp.isDone();
    }

    public boolean isStopped() {
        return ulp.isStopped();
    }

    void start() { /* calls userlandprocess’ start() */
        ulp.start();
    }

    public void setPriority(OS.PriorityType newPriority) {
        priority = newPriority;
    }
}
