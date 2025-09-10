public class Init extends UserlandProcess {
    @Override
    public void main() {
        OS.CreateProcess(new HelloWorld());
        OS.CreateProcess(new GoodbyeWorld());
        while (true) {
            try {
                System.out.println("[Init] permits: " + semaphore.availablePermits());
                cooperate();
                Thread.sleep(50);
            } catch (Exception ignored) {
            }
        }
    }

//    @Override
//    public void run() {
//        System.out.println("[Init] Permits at construction: " + semaphore.availablePermits());
//        super.run();
//    }
    @Override
    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
            System.out.println("[Init] About to switch...");
            OS.switchProcess(); // This will call stop() -> acquireUninterruptibly()
        }
    }
}
