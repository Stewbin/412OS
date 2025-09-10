import java.util.*;

public class Scheduler {
    private final List<PCB> processes = new LinkedList<>();
    private final Timer timer = new Timer();
    public PCB currentlyRunning;

    public Scheduler() {
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentlyRunning != null) {
                    System.out.println("[Scheduler] Quantum Expired");
                    currentlyRunning.requestStop();
                }
            }
        }, 250, 250);
    }

    public int CreateProcess(UserlandProcess up, OS.PriorityType p) {
//        System.out.printf("[Scheduler] Creating: <%s>\n", up.getClass().getName());
        var newPCB = new PCB(up, p);
        processes.add(newPCB);
        // if nothing running, start something
        if (currentlyRunning == null) {
            SwitchProcess();
        }
        return newPCB.pid;
    }

    public void SwitchProcess() {
        // if at startup, or process done, don't add to queue
        if (currentlyRunning != null && !currentlyRunning.isDone()) {
            processes.addLast(currentlyRunning);
        }
        currentlyRunning = processes.removeFirst();
    }
}
