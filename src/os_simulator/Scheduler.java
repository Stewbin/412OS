package os_simulator;

import java.time.Clock;
import java.util.*;

import static os_simulator.OS.PriorityType;

public class Scheduler {
    public static final long QUANTUM = 250;
    public PCB currentlyRunning;
    private final Timer timer;

    private final List<PCB> interactiveProcesses = new LinkedList<>();
    private final List<PCB> realtimeProcesses = new LinkedList<>();
    private final List<PCB> backgroundProcesses = new LinkedList<>();
    private final Clock clock = Clock.systemUTC();
    private final long SEED = 412;
    private final Random rng = new Random(SEED);
    private final PriorityQueue<PCB> sleeping = new PriorityQueue<>((o1, o2) -> (int) (o1.wakeTime - o2.wakeTime));

    private final HashMap<Integer, PCB> allPCBs = new HashMap<>();
    private final HashMap<Integer, PCB> waiting = new HashMap<>();

    private final Kernel ki; // kernel instance

    public Scheduler(Kernel ki) {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentlyRunning != null) {
                    currentlyRunning.requestStop();
                }
            }
        }, QUANTUM, QUANTUM);
        this.ki = ki;
    }

    public int CreateProcess(UserlandProcess up, OS.PriorityType p) {
        var newPCB = new PCB(up, p);
        addToCorrectQueue(newPCB);
        allPCBs.put(newPCB.pid, newPCB);

        // if nothing running, start something
        if (currentlyRunning == null) {
            SwitchProcess();
        }
        return newPCB.pid;
    }

    public void SwitchProcess() {
        Hardware.ClearTLB();
        wakeUpPCBs(); // check for any processes that should be woken up

        // add currentlyRunning back to process queues
        if (currentlyRunning != null && !currentlyRunning.isDone()) {
            ki.CloseAllOpenDevices(currentlyRunning);
            addToCorrectQueue(currentlyRunning);
            handleDemotion(currentlyRunning); // `currentlyRunning` != null => it cooperated
        }

        // select next currentlyRunning using probabilistic discipline
        currentlyRunning = switch (selectNextPriority()) {
            case PriorityType.realtime -> realtimeProcesses.removeFirst();
            case PriorityType.interactive -> interactiveProcesses.removeFirst();
            case PriorityType.background -> backgroundProcesses.removeFirst();
        };
    }

    private void handleDemotion(PCB pcb) {
        // demote process to lower priority if it times out more than 5 times in a row
        if (pcb.incrementTimeouts()) {
            int currentPriority = pcb.getPriority().ordinal();
            if (currentPriority < OS.PriorityType.background.ordinal()) {
                OS.PriorityType lowerPriority = OS.PriorityType.values()[currentPriority + 1];
                pcb.setPriority(lowerPriority);
            }
        }
    }

    private void wakeUpPCBs() {
        while (!sleeping.isEmpty()) {
            var cur = sleeping.peek();
            if (cur.wakeTime < clock.millis()) {
                break;
            }
            var pcb = Objects.requireNonNull(sleeping.poll());
            addToCorrectQueue(pcb);
        }
    }

    private void addToCorrectQueue(PCB pcb) {
        switch (pcb.getPriority()) {
            case PriorityType.realtime -> realtimeProcesses.add(pcb);
            case PriorityType.background -> backgroundProcesses.add(pcb);
            case PriorityType.interactive -> interactiveProcesses.add(pcb);
        }
    }

    private PriorityType selectNextPriority() {
        float x = rng.nextFloat(); // 0.0 <= x <= 1.0
        int nextPriority = 2;

        if (!realtimeProcesses.isEmpty()) {
            if (x < 0.6) { // 60% chance of selecting realtime process
                nextPriority = 0;
            } else if (x < 0.9) { // 30% chance interactive
                nextPriority = 1;
            }
            // 10% chance background
        } else if (!interactiveProcesses.isEmpty()) {
            if (x < 0.75) { // 75% chance interactive
                nextPriority = 1;
            }
            // 25% chance background
        }

        return handleEmptyQueue(nextPriority);
    }

    private PriorityType handleEmptyQueue(int priority) {
        if (realtimeProcesses.isEmpty() && interactiveProcesses.isEmpty() && backgroundProcesses.isEmpty()) {
            throw new RuntimeException("No running processes");
        }
        if (priority == 0 && realtimeProcesses.isEmpty()) {
            priority = 1;
        }
        if (priority == 1 && interactiveProcesses.isEmpty()) {
            priority = 2;
        }
        if (priority == 2 && backgroundProcesses.isEmpty()) {
            priority = 1;
        }
        return OS.PriorityType.values()[priority];
    }

    public void UnscheduleCurrentlyRunning() {
        allPCBs.remove(currentlyRunning.pid);
        ki.CloseAllOpenDevices(currentlyRunning);
        currentlyRunning = null; // leave for garbage collection
        SwitchProcess(); // find something else to run
    }

    public void Sleep(int millis) {
        // put `currentlyRunning` into `sleeping`
        currentlyRunning.wakeTime = millis + clock.millis();
        sleeping.add(currentlyRunning);

        handlePromotion(currentlyRunning);

        currentlyRunning = null; // remove `currentlyRunning` from active queues
        SwitchProcess(); // start next process
    }

    private void handlePromotion(PCB pcb) {
        // promote `currentlyRunning` to higher priority if slept more than 5 times in a row
        if (pcb.incrementEarlySwitches()) {
            int currentPriorityOrdinal = pcb.getPriority().ordinal();
            if (currentPriorityOrdinal > PriorityType.realtime.ordinal()) {
                var higherPriority = PriorityType.values()[currentPriorityOrdinal - 1];
                pcb.setPriority(higherPriority);
            }
        }
    }

    public int GetPidByName(final String name) {
        for (var pcb : allPCBs.values()) {
            if (pcb.getName().equals(name)) {
                return pcb.pid;
            }
        }
        return -1;
    }

    public PCB GetPcbByPid(final int pid) {
        return allPCBs.get(pid);
    }

    public void MoveCurrentToWaiting() {
        waiting.put(currentlyRunning.pid, currentlyRunning);
        currentlyRunning.isWaitingForMessage = true;
        currentlyRunning = null; // don't add back
    }

    public void CheckMessagesOf(int pid) {
        var target = waiting.get(pid);
        if (target != null && !target.messageQueue.isEmpty()) {
            addToCorrectQueue(target);
            waiting.remove(pid);
        }
    }

    public PCB getRandomProcess() {
        return allPCBs.values().iterator().next(); // HashMap iteration is random
    }
}
