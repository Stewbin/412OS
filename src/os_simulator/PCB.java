package os_simulator;

import java.util.Arrays;
import java.util.LinkedList;

public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private final UserlandProcess ulp;

    private OS.PriorityType priority;
    public long wakeTime;
    private int timeouts = 0;
    private int earlySwitches = 0;

    public final int MAX_DEVICES = 10;
    public int[] deviceIds = new int[MAX_DEVICES];
    private final String name;

    public LinkedList<KernelMessage> messageQueue = new LinkedList<>();
    public boolean isWaitingForMessage;

    public VirtualToPhysicalMapping[] PageTable = new VirtualToPhysicalMapping[100]; // virtual pages -> physical pages

    public PCB(UserlandProcess up, OS.PriorityType priority) {
        pid = nextPid++;
        this.ulp = up;
        name = ulp.getClass().getSimpleName() + "-" + pid;
        ulp.setThreadName(name);
        this.priority = priority;
        Arrays.fill(deviceIds, -1);
    }

    public boolean incrementTimeouts() {
        timeouts++;
        earlySwitches = 0;
        if (timeouts >= 5) {
            // reset after demotion
            timeouts = 0;
            return true;
        }
        return false;
    }

    public boolean incrementEarlySwitches() {
        earlySwitches++;
        timeouts = 0;
        if (earlySwitches >= 5) {
            // reset after promotion
            earlySwitches = 0;
            return true;
        }
        return false;
    }

    public String getName() {
        return name;
    }

    OS.PriorityType getPriority() {
        return priority;
    }

    public void requestStop() {
        ulp.requestStop();
    }

    /* calls UserLandProcess’ stop. Loops with Thread.sleep() until ulp.isStopped() is true.  */
    public void stop() {
//        do {
//            ulp.stop();
//            try {
//                Thread.sleep(5);
//            } catch (Exception ignored) {
//            }
//        } while (!ulp.isStopped());
        ulp.stop();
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
