public class Init extends UserlandProcess {
    @Override
    public void main() {
//        System.out.println("[Init] Request Creation: HelloWorld");
        OS.CreateProcess(new HelloWorld());
//        System.out.println("[Init] Request Creation: GoodbyeWorld");
        OS.CreateProcess(new GoodbyeWorld());
        while (true) {
            try {
//                System.out.println("[Init] semaphore (before cooperate): " + semaphore.availablePermits());
                System.out.println("ininininit!");
                cooperate();
                Thread.sleep(50);
            } catch (Exception ignored) {
            }
        }
    }

//    @Override
//    public void run() {
//        System.out.println("[Init] Finished construction");
//        System.out.println("[Init] Stopping...");
//        super.run();
//    }

    @Override
    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
            System.out.println("[Init] Switching out");
            OS.switchProcess();
            System.out.println("[Init] Resumed"); // should not be printing adjacent to above statement?
        }
    }
}
