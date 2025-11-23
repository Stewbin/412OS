package os_simulator;

import java.util.ArrayList;
import java.util.List;

public class OS {
    private static final Kernel ki = new Kernel(); // The one and only one instance of the kernel.

    public static List<Object> parameters = new ArrayList<>();
    public static volatile Object retVal;

    public enum CallType {SwitchProcess, SendMessage, Open, Close, Read, Seek, Write, GetMapping, CreateProcess, Sleep, GetPID, AllocateMemory, FreeMemory, GetPIDByName, WaitForMessage, Exit}

    public static CallType currentCall;


    private static void startTheKernel() {
        // start kernel
        ki.start();

        // stop whatever is currently running
        PCB currentlyRunning = ki.getCurrentlyRunning();
        if (currentlyRunning != null) {
            currentlyRunning.stop();
        }
    }

    public static void SwitchProcess() {
        parameters.clear();
        currentCall = CallType.SwitchProcess;
        startTheKernel();
    }

    public static void Startup(UserlandProcess init) {
        try {
            Thread.sleep(500);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // essential processes
        CreateProcess(new IdleProcess(), PriorityType.background);
        CreateProcess(init, PriorityType.interactive);
    }

    public enum PriorityType {realtime, interactive, background}

    public static int CreateProcess(UserlandProcess up, PriorityType priority) {
        parameters.clear();
        parameters.add(up);
        parameters.add(priority);
        currentCall = CallType.CreateProcess;
        startTheKernel();

        // wait for Kernel to finish at startup
        while (retVal == null)
            Thread.onSpinWait();

        return (int) retVal;
    }

    public static int GetPID() {
        parameters.clear();
        currentCall = CallType.GetPID;
        startTheKernel();
        return (int) retVal;
    }

    public static void Exit() {
        parameters.clear();
        currentCall = CallType.Exit;
        startTheKernel();
    }

    public static void Sleep(int mills) {
        parameters.clear();
        parameters.add(mills);
        currentCall = CallType.Sleep;
        startTheKernel();
    }

    // Devices
    public static int Open(String s) {
        parameters.clear();
        parameters.add(s);
        currentCall = CallType.Open;
        startTheKernel();
        return (int) retVal;
    }

    public static void Close(int id) {
        parameters.clear();
        parameters.add(id);
        currentCall = CallType.Close;
        startTheKernel();
    }

    public static byte[] Read(int id, int size) {
        parameters.clear();
        parameters.add(id);
        parameters.add(size);
        currentCall = CallType.Read;
        startTheKernel();
        return (byte[]) retVal;
    }

    public static void Seek(int id, int to) {
        parameters.clear();
        parameters.add(id);
        parameters.add(to);
        currentCall = CallType.Seek;
        startTheKernel();
    }

    public static int Write(int id, byte[] data) {
        parameters.clear();
        parameters.add(id);
        parameters.add(data);
        currentCall = CallType.Write;
        startTheKernel();
        return (int) retVal;
    }

    // Messages
    public static void SendMessage(KernelMessage km) {
        parameters.clear();
        parameters.add(km);
        currentCall = CallType.SendMessage;
        startTheKernel();
    }

    public static KernelMessage WaitForMessage() {
        parameters.clear();
        currentCall = CallType.WaitForMessage;
        startTheKernel();
        return (KernelMessage) retVal;
    }

    public static int GetPidByName(String name) {
        parameters.clear();
        parameters.add(name);
        currentCall = CallType.GetPIDByName;
        startTheKernel();
        return (int) retVal;
    }

    // Memory
    public static void GetMapping(int virtualPage) {
        parameters.clear();
        parameters.add(virtualPage);
        currentCall = CallType.GetMapping;
        startTheKernel();
    }

    /**
     * @param size Number of contiguous bytes of memory
     * @return Start virtual address of allocated memory
     */
    public static int AllocateMemory(int size) {
        if (size % 1024 != 0) {
            throw new IllegalArgumentException("Size must be a multiple of 1024");
        }
        parameters.clear();
        parameters.add(size);
        currentCall = CallType.AllocateMemory;
        startTheKernel();
        return (int) OS.retVal;
    }

    /**
     * @param pointer Start virtual address of memory to free
     * @param size    Length of (contiguous) memory to free
     * @return True on success
     */
    public static boolean FreeMemory(int pointer, int size) {
        if (size % 1024 != 0) {
            throw new IllegalArgumentException("Size must be a multiple of 1024");
        }
        parameters.clear();
        parameters.add(pointer);
        parameters.add(size);
        currentCall = CallType.FreeMemory;
        startTheKernel();
        return (boolean) retVal;
    }
}
