package os_simulator;

import os_simulator.devices.VirtualFileSystem;

import java.util.Arrays;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler;
    private static final VirtualFileSystem vfs = new VirtualFileSystem();
    private final boolean[] physicalPageInUse = new boolean[Hardware.NUM_PAGES]; // free list

    public PCB getCurrentlyRunning() {
        return scheduler.currentlyRunning;
    }

    private final int swapFile;
    private int nextPageToWriteOut;

    public Kernel() {
        super();
        scheduler = new Scheduler(this);

        // create swap file
        swapFile = vfs.Open("file swapFile");
        nextPageToWriteOut = 0;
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
                // Memory
                case AllocateMemory -> OS.retVal = AllocateMemory((int) OS.parameters.getFirst());
                case GetMapping -> GetMapping((int) OS.parameters.getFirst());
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
        // look up virtualPage in {pcb}'s page table
        var mapping = pcb.PageTable[virtualPage];
        if (mapping == null) {
            System.out.println("<<< SEGMENTATION FAULT (Killed: " + pcb.getName() + ") >>>");
            Exit();
            return;
        }
        // find physical page to give
        var physicalPage = mapping.physicalPage;
        if (physicalPage == -1) physicalPage = nextFreePage();
        if (physicalPage == -1) physicalPage = HandlePageSwap();
        if (physicalPage == -1) throw new RuntimeException("WE'RE OUT OF RAM!!");

        // clean up page before giving
        final var PHYSICAL_MEMORY = Hardware.GetPhysicalMemory();
        int physicalAddress = physicalPage * Hardware.PAGE_SIZE;
        if (mapping.diskPage != -1) {
            // copy back page data from disk
            vfs.Seek(swapFile, mapping.diskPage);
            var diskData = vfs.Read(swapFile, Hardware.PAGE_SIZE);
            System.arraycopy(diskData, 0, PHYSICAL_MEMORY, physicalAddress, Hardware.PAGE_SIZE);
        } else {
            // zero out page
            Arrays.fill(PHYSICAL_MEMORY, physicalAddress, physicalAddress + Hardware.PAGE_SIZE, (byte) 0);
        }

        // randomly place mapping in TLB
        int row = (int) (Math.random() * 2);
        Hardware.PlaceInTLB(virtualPage, physicalPage, row);
    }

    private int HandlePageSwap() {
        int victimPage;
        do {
            victimPage = StealFrom(scheduler.getRandomProcess());
        } while (victimPage == -1);
        return victimPage;
    }

    private int StealFrom(PCB victim) {
        for (var victimMapping : victim.PageTable) {
            if (victimMapping == null) continue;
            var physicalPage = victimMapping.physicalPage;
            if (physicalPage == -1) continue;

            // copy victim page to buffer
            int physicalStartIndex = physicalPage * Hardware.PAGE_SIZE;
            byte[] pageBuffer = new byte[Hardware.PAGE_SIZE];
            final var PHYSICAL_MEMORY = Hardware.GetPhysicalMemory();
            System.arraycopy(PHYSICAL_MEMORY, physicalStartIndex, pageBuffer, 0, Hardware.PAGE_SIZE);

            // write the buffer to out to disk
            vfs.Seek(swapFile, nextPageToWriteOut * Hardware.PAGE_SIZE); // seek to the write location
            vfs.Write(swapFile, pageBuffer);

            // update victim mapping
            victimMapping.physicalPage = -1; // mark page as no longer in RAM to victim
            victimMapping.diskPage = nextPageToWriteOut++;
            return physicalPage;
        }
        return -1;
    }

    private int AllocateMemory(int size) {
        int numPages = size / Hardware.PAGE_SIZE;
        int startPage = findHoleOfSize(numPages);
        if (startPage == -1) {
            return -1;
        }
        PCB pcb = getCurrentlyRunning();
        for (int i = startPage; i < startPage + numPages; i++) {
            pcb.PageTable[i] = new VirtualToPhysicalMapping();
        }
        return startPage * Hardware.PAGE_SIZE;
    }

    private boolean FreeMemory(int pointer, int size) {
        int virtualPage = pointer / Hardware.PAGE_SIZE;
        int numPages = size / Hardware.PAGE_SIZE;
        PCB pcb = getCurrentlyRunning();
        if (pcb.PageTable[virtualPage] == null) // pointer already freed
            return false;
        for (int i = virtualPage; i < virtualPage + numPages; i++) {
            pcb.PageTable[i] = null;
            physicalPageInUse[i] = false;
        }
        return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
        // mark {currentlyRunning}'s pages as free
        var pcb = getCurrentlyRunning();
        for (int i = 0; i < pcb.PageTable.length; i++) {
            var entry = pcb.PageTable[i];
            if (entry != null && entry.physicalPage != -1) {
                physicalPageInUse[i] = false;
                entry = null;
            }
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
            if (pcb.PageTable[i] != null) start = i + 1;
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
            if (!physicalPageInUse[j]) {
                return lastReturnedPage = j;
            }
        }
        return -1;
    }
}