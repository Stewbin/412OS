import java.util.Arrays;

public class Kernel extends Process {
    private final Scheduler scheduler;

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
//            System.out.println(
//                    Arrays.toString(
//                            scheduler.processes.stream().map(pcb -> pcb.ulp.getClass().getName()).toArray()
//                    )
//            );
            System.out.println("Kernel: " + OS.currentCall);
            switch (OS.currentCall) { // get a job from OS, do it
                case CreateProcess -> // Note how we get parameters from OS and set the return value
                {
                    OS.retVal = CreateProcess((UserlandProcess) OS.parameters.get(0), (OS.PriorityType) OS.parameters.get(1));
//                    System.out.println("[Kernel] Finished creation");
                }
                case SwitchProcess -> SwitchProcess();
                /*
                // Priority Scheduler
                case Sleep -> Sleep((int) OS.parameters.get(0));
                case GetPID -> OS.retVal = GetPid();
                case Exit -> Exit();
                // Devices
                case Open ->
                case Close ->
                case Read ->
                case Seek ->
                case Write ->
                // Messages
                case GetPIDByName ->
                case SendMessage ->
                case WaitForMessage ->
                // Memory
                case GetMapping ->
                case AllocateMemory ->
                case FreeMemory ->
                 */
            }
//            System.out.printf("[Kernel] Starting: <%s>\n", scheduler.currentlyRunning.ulp);
            scheduler.currentlyRunning.start(); // start next process
//            System.out.println("[Kernel] Sleeping...");
            stop(); // stop myself
        }
    }

    private void SwitchProcess() {
//        System.out.println(
//                "Processes: " +
//                Arrays.toString(
//                        scheduler.processes.stream().map(pcb -> pcb.ulp.getClass().getName()).toArray()
//                )
//        );
//        System.out.println("[Kernel] Switching process");
        scheduler.SwitchProcess();
    }

    // For assignment 1, you can ignore the priority. We will use that in assignment 2
    private int CreateProcess(UserlandProcess up, OS.PriorityType priority) {
//        System.out.println("[Kernel] Creating: " + up);
        return scheduler.CreateProcess(up, priority);
    }

    private void Sleep(int mills) {
    }

    private void Exit() {
    }

    private int GetPid() {
        return 0; // change this
    }

    private int Open(String s) {
        return 0; // change this
    }

    private void Close(int id) {
    }

    private byte[] Read(int id, int size) {
        return null; // change this
    }

    private void Seek(int id, int to) {
    }

    private int Write(int id, byte[] data) {
        return 0; // change this
    }

    private void SendMessage(/*KernelMessage km*/) {
    }

    private KernelMessage WaitForMessage() {
        return null;
    }

    private int GetPidByName(String name) {
        return 0; // change this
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