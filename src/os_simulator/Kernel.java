package os_simulator;

import os_simulator.devices.VirtualFileSystem;

import java.util.Arrays;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler;
    private static final VirtualFileSystem vfs = new VirtualFileSystem();
    private final boolean[] pageInUse = new boolean[Hardware.NUM_PAGES]; // free list

    public PCB getCurrentlyRunning() {
        return scheduler.currentlyRunning;
    }

    public Kernel() {
        super();
        scheduler = new Scheduler(this);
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
                // Memory
                case FreeMemory -> OS.retVal = FreeMemory((int) OS.parameters.get(0), (int) OS.parameters.get(1));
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
        FreeAllMemory(getCurrentlyRunning());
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

    public void CloseAllOpenDevices(PCB pcb) {
        for (int deviceId : pcb.deviceIds) {
            if (deviceId == -1) continue;
            Close(deviceId);
        }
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
            SwitchProcess(); // start new process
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
        var physicalPage = pcb.PageTable[virtualPage];
        if (physicalPage == -1) {
            System.out.println("<<< SEGMENTATION FAULT (Killed: " + pcb.getName() + ") >>>");
            FreeAllMemory(getCurrentlyRunning());
            scheduler.UnscheduleCurrentlyRunning();
            return;
        }
        // randomly place mapping in pcb's TLB
        int row = (int) (Math.random() * 2);
        Hardware.PlaceInTLB(virtualPage, physicalPage, row);
    }

    private int AllocateMemory(int size) {
        int numPages = size / Hardware.PAGE_SIZE;
        int startPage = findHoleOfSize(numPages);
        if (startPage == -1) {
            return -1;
        }
        for (int i = startPage; i < startPage + numPages; i++) {
            int physicalPage = nextFreePage();
            if (physicalPage == -1)
                throw new RuntimeException("Out of physical pages");

            getCurrentlyRunning().PageTable[i] = physicalPage;
            pageInUse[physicalPage] = true;
        }
        return startPage * Hardware.PAGE_SIZE;
    }

    private boolean FreeMemory(int pointer, int size) {
        int virtualPage = pointer / Hardware.PAGE_SIZE;
        int numPages = size / Hardware.PAGE_SIZE;
        PCB pcb = getCurrentlyRunning();
        if (pcb.PageTable[virtualPage] == -1) // pointer already freed
            return false;
        for (int i = virtualPage; i < virtualPage + numPages; i++) {
            pcb.PageTable[i] = -1;
            pageInUse[i] = false;
        }
        return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
        // mark CR's pages as free
        var pcb = getCurrentlyRunning();
        for (int i = 0; i < pcb.PageTable.length; i++) {
            if (pcb.PageTable[i] == -1) continue;
            pageInUse[i] = false;
        }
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
        } else {
            System.out.println("===(after)===");
        }
        System.out.println("[Kernel] OS.currentCall = " + OS.currentCall);
        System.out.println("[Kernel] OS.parameters = " + OS.parameters);
        System.out.println("[Kernel] OS.retVal = " + OS.retVal);
        System.out.println("[Kernel] Currently Running: " + getCurrentlyRunning().getName());
    }

    /**
     * Finds contiguous block of free virtual memory in currently running PCB
     *
     * @param size Size of hole
     * @return Start address of hole
     */
    private int findHoleOfSize(int size) {
        if (size == 0) return -1;
        int start = 0;
        PCB pcb = getCurrentlyRunning();
        for (int i = 0; i < pcb.PageTable.length; i++) {
            if (pcb.PageTable[i] != -1) start = i + 1;
            if (i + 1 - start == size) return start;
        }
        return -1;
    }

    private int lastReturnedPage = 0;

    /**
     * @return Physical page number of next free page
     */
    private int nextFreePage() {
        for (int i = 0; i < Hardware.NUM_PAGES; i++) {
            int j = (lastReturnedPage + i) % Hardware.PAGE_SIZE;
            if (!pageInUse[j]) {
                return lastReturnedPage = j;
            }
        }
        return -1;
    }
}