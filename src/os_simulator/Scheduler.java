package os_simulator;

import java.time.Clock;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static os_simulator.OS.PriorityType;

public class Scheduler {
    private final List<PCB> interactiveProcesses = new LinkedList<>();
    private final List<PCB> realtimeProcesses = new LinkedList<>();
    private final List<PCB> backgroundProcesses = new LinkedList<>();
    public static final long QUANTUM = 250;
    public PCB currentlyRunning;
    private final Timer timer;

    private final Clock clock = Clock.systemUTC();

    private final long SEED = 412;
    private final Random rng = new Random(SEED);

    private final PriorityQueue<PCB> sleeping = new PriorityQueue<>((o1, o2) -> (int) (o1.wakeTime - o2.wakeTime));

    public Scheduler() {
        timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (currentlyRunning != null) {
                    currentlyRunning.requestStop();
                }
                assertAllStopped(realtimeProcesses);
                assertAllStopped(interactiveProcesses);
                assertAllStopped(backgroundProcesses);
            }
        }, QUANTUM, QUANTUM);
    }

    private void assertAllStopped(List<PCB> q) {
        assert q.stream().allMatch(PCB::isStopped);
    }

    private void printQueues() {
        Function<Collection<PCB>, ?> f = (_Processes) -> _Processes.stream().map(PCB::getName).collect(Collectors.joining(", "));
        System.out.println("==========================");
        System.out.println("Realtime Processes: [" + f.apply(realtimeProcesses) + "]");
        System.out.println("Interactive Processes: [" + f.apply(interactiveProcesses) + "]");
        System.out.println("Background Processes: [" + f.apply(backgroundProcesses) + "]");
        System.out.println("Sleeping: [" + f.apply(sleeping) + "]");
        if (currentlyRunning != null) {
            System.out.println("CurrentlyRunning: " + currentlyRunning.getName());
        }
        System.out.println("==========================");
    }

    public int CreateProcess(UserlandProcess up, OS.PriorityType p) {
        var newPCB = new PCB(up, p);
        addToCorrectQueue(newPCB);
        // if nothing running, start something
        if (currentlyRunning == null) {
            SwitchProcess();
        }
        return newPCB.pid;
    }

    public void SwitchProcess() {
        // check for any processes that should be woken up
        wakeUpPCBs();

        // add currentlyRunning back to process queues
        if (currentlyRunning != null && !currentlyRunning.isDone()) { // if nothing running, or done running, don't add back
            assert currentlyRunning.isStopped();
            addToCorrectQueue(currentlyRunning);
            handleDemotion(currentlyRunning); // `currentlyRunning` != null => it timed out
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
            System.out.printf("[Scheduler] %s got Demoted!\n", pcb.getName());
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
//            System.out.println("[Scheduler] Waking up: " + pcb.getName());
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
        currentlyRunning = null; // discard `currentlyRunning`
        SwitchProcess(); // find something else to run
    }

    public void Sleep(int millis) {
        // put `currentlyRunning` into `sleeping`
        currentlyRunning.wakeTime = millis + clock.millis();
        sleeping.add(currentlyRunning);

        handlePromotion(currentlyRunning);

        currentlyRunning = null; // remove `currentlyRunning` from active queues
        SwitchProcess();         // start next process
    }

    private void handlePromotion(PCB pcb) {
        // promote `currentlyRunning` to higher priority if slept more than 5 times in a row
        if (pcb.incrementEarlySwitches()) {
            System.out.printf("[Scheduler] %s got Promoted!\n", pcb.getName());
            int currentPriority = pcb.getPriority().ordinal();
            if (currentPriority > PriorityType.realtime.ordinal()) {
                var higherPriority = PriorityType.values()[currentPriority - 1];
                pcb.setPriority(higherPriority);
            }
        }
    }
}
