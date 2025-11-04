package os_simulator;

import os_simulator.devices.VirtualFileSystem;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler;
    private static final VirtualFileSystem vfs = new VirtualFileSystem();
    private final boolean[] pageInUse = new boolean[Hardware.NUM_PAGES]; // keeps track of assigned status of all pages

    public PCB getCurrentlyRunning() {
        return scheduler.currentlyRunning;
    }

    public Kernel() {
        super();
        scheduler = new Scheduler();
    }

    @Override
    public void main() {
        setThreadName("Kernel");
        while (true) { // Warning on infinite loop is OK...

//            printDetails(true);
//            waitForUlpStop();

            switch (OS.currentCall) { // get a job from OS, do it
                case CreateProcess -> // Note how we get parameters from OS and set the return value
                        OS.retVal = CreateProcess((UserlandProcess) OS.parameters.get(0), (OS.PriorityType) OS.parameters.get(1));
                case SwitchProcess -> SwitchProcess();
                // Priority Scheduler
                case Exit -> Exit();
                case GetPID -> OS.retVal = GetPid();
                case Sleep -> Sleep((int) OS.parameters.getFirst());
                // Devices
                case Open -> OS.retVal = Open((String) OS.parameters.getFirst());
                case Close -> Close((int) OS.parameters.getFirst());
                case Read -> OS.retVal = Read((int) OS.parameters.get(0), (int) OS.parameters.get(1));
                case Seek -> Seek((int) OS.parameters.get(0), (int) OS.parameters.get(1));
                case Write -> OS.retVal = Write((int) OS.parameters.get(0), (byte[]) OS.parameters.get(1));
                // Messages
                case GetPIDByName -> OS.retVal = GetPidByName((String) OS.parameters.getFirst());
                case SendMessage -> SendMessage((KernelMessage) OS.parameters.getFirst());
                case WaitForMessage -> OS.retVal = WaitForMessage();
                case AllocateMemory -> OS.retVal = AllocateMemory((int) OS.parameters.getFirst());
                case GetMapping -> GetMapping((int) OS.parameters.getFirst());
                /*
                // Memory
                case FreeMemory ->
                 */
            }

            // handle if new process was waiting for a msg.
            if (getCurrentlyRunning().isWaitingForMessage) {
                OS.retVal = getCurrentlyRunning().messageQueue.poll();
                getCurrentlyRunning().isWaitingForMessage = false;
            }

//            printDetails(false);
            getCurrentlyRunning().start(); // start next process
            stop(); // stop itself
        }
    }

    private void SwitchProcess() {
        scheduler.SwitchProcess();
    }

    // For assignment 1, you can ignore the priority. We will use that in assignment 2
    private int CreateProcess(UserlandProcess up, OS.PriorityType priority) {
//        System.out.println("[Kernel] CP called");
        return scheduler.CreateProcess(up, priority);
    }

    private void Sleep(int mills) {
        scheduler.Sleep(mills);
    }

    private void Exit() {
        scheduler.UnscheduleCurrentlyRunning();
    }

    private int GetPid() {
        return getCurrentlyRunning().pid;
    }

    public int Open(String s) {
        var devices = getCurrentlyRunning().deviceIds;
        for (int i = 0; i < devices.length; i++) {
            if (devices[i] == -1) {
                devices[i] = vfs.Open(s);
                return i;
            }
        }
        return -1; // no space for new device
    }

    public void Close(int id) {
        getCurrentlyRunning().deviceIds[id] = -1;
        vfs.Close(id);
    }

    public byte[] Read(int id, int size) {
        return vfs.Read(id, size);
    }

    public void Seek(int id, int to) {
        vfs.Seek(id, to);
    }

    public int Write(int id, byte[] data) {
        return vfs.Write(id, data);
    }

    private void SendMessage(KernelMessage km) {
        var curPid = getCurrentlyRunning().pid;
        var copy = new KernelMessage(km, curPid);
        var receiver = scheduler.GetPcbByPid(km.receiver);
        if (receiver == null) return;
        receiver.messageQueue.add(copy);
        scheduler.CheckMessagesOf(km.receiver);
    }

    private KernelMessage WaitForMessage() {
        if (getCurrentlyRunning().messageQueue.isEmpty()) {
            scheduler.MoveCurrentToWaiting();
            return null;
        }
        return getCurrentlyRunning().messageQueue.poll();
    }

    private int GetPidByName(String name) {
        return scheduler.GetPidByName(name);
    }

    private void GetMapping(int virtualPage) {
        PCB pcb = getCurrentlyRunning();

        // look up virtualPage in pcb's page table
        var physicalPage = pcb.MemoryMap[virtualPage];
        if (physicalPage == -1) {
            throw new RuntimeException("Segmentation Fault (virtualPage: " + virtualPage + ")");
        }
        // randomly place mapping in pcb's TLB
        int r = (int) (Math.random() * 2);
        Hardware.PlaceInTLB(virtualPage, physicalPage, r);
    }

    private int AllocateMemory(int size) {
        int numPages = size / Hardware.PAGE_SIZE;
        int virtualPage = findHoleOfSize(numPages);
        if (virtualPage == -1) {
            throw new RuntimeException("Simulator out of memory");
        }
        for (int i = 0; i < numPages; i++) {
            int v = virtualPage + i;
            pageInUse[v] = true;
            getCurrentlyRunning().MemoryMap[v] = nextFreePage();
        }
        return virtualPage * Hardware.PAGE_SIZE;
    }

    private boolean FreeMemory(int pointer, int size) {
        return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
    }

    void waitForUlpStop() {
        if (getCurrentlyRunning() == null) return;
        while (!getCurrentlyRunning().isStopped()) {
            Thread.onSpinWait();
            try {
                Thread.sleep(Scheduler.QUANTUM / 10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            System.out.println("[Kernel] Waiting...");
        }
        if (!getCurrentlyRunning().isStopped()) {
            System.out.println("getCurrentlyRunning().getName() = " + getCurrentlyRunning().getName());
            throw new RuntimeException("IT DIDN'T STOP WHEN I TOLD I IT TO");
        }
    }

    void printDetails(boolean beforeSwitch) {
        if (getCurrentlyRunning() == null) return;
        if (beforeSwitch) {
            System.out.println("===(before)===");
        }
        else {
            System.out.println("===(after)===");
        }
        System.out.println("[Kernel] OS.currentCall = " + OS.currentCall);
        System.out.println("[Kernel] OS.parameters = " + OS.parameters);
        System.out.println("[Kernel] OS.retVal = " + OS.retVal);
        System.out.println("[Kernel] Currently Running: " + getCurrentlyRunning().getName());
    }

    /**
     * Finds contiguous block of free virtual memory in currently running PCB
     * @param size Size of hole
     * @return Start address of hole
     */
    private int findHoleOfSize(int size) {
        int start = 0;
        PCB pcb = getCurrentlyRunning();
        for (int i = 0; i < pcb.MemoryMap.length; i++) {
            if (pcb.MemoryMap[i] != -1) start = i + 1;
            if (i - start + 1 == size) return start;
        }
        return -1;
    }

    /**
     * @return Physical page number of next free page
     */
    private int nextFreePage() {
        for (int i = 0; i < pageInUse.length; i++) {
            if (!pageInUse[i]) {
                return i;
            }
        }
        return -1;
    }
}