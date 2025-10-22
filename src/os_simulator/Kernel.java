package os_simulator;

import os_simulator.devices.VirtualFileSystem;

public class Kernel extends Process implements Device {
    private final Scheduler scheduler;
    private static final VirtualFileSystem vfs = new VirtualFileSystem();

    public PCB getCurrentlyRunning() {
        return scheduler.currentlyRunning;
    }

    public Kernel() {
        super();
        scheduler = new Scheduler();
    }

    @Override
    public void main() {
        while (true) { // Warning on infinite loop is OK...


//            if (getCurrentlyRunning() != null) {
//                var n = getCurrentlyRunning().getName();
//                if ("Ping".equals(n) || "Pong".equals(n)) {
//                    System.out.println("[Kernel] Caller: " + n + ", Call: " + OS.currentCall);
//                }
//            }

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
                /*
                // Memory
                case GetMapping ->
                case AllocateMemory ->
                case FreeMemory ->
                 */
            }

            // handle if new process was waiting for a msg.
            if (getCurrentlyRunning().isWaitingForMessage) {
                OS.retVal = getCurrentlyRunning().messageQueue.poll();
                getCurrentlyRunning().isWaitingForMessage = false;
            }

            getCurrentlyRunning().start(); // start next process
            stop(); // stop itself
        }
    }

    private void SwitchProcess() {
        scheduler.SwitchProcess();
    }

    // For assignment 1, you can ignore the priority. We will use that in assignment 2
    private int CreateProcess(UserlandProcess up, OS.PriorityType priority) {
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
    }

    private int AllocateMemory(int size) {
        return 0; // change this
    }

    private boolean FreeMemory(int pointer, int size) {
        return true;
    }

    private void FreeAllMemory(PCB currentlyRunning) {
    }

}