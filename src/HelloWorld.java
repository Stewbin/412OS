public class HelloWorld extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
//            System.out.println("Hello World");
            System.out.println("[HelloWorld] Permits: " + semaphore.availablePermits());
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
            }
        }
    }
//    static int instances = 0;
//    public HelloWorld() {
//        super();
//        System.out.println("HW Instances: " + ++instances);
//    }
//    @Override
//    public void stop() {
//        System.out.printf("[HW] Closing semaphore: %d\n", semaphore.availablePermits());
//        super.stop();
//    }
@Override
public void cooperate() {
    if (quantumExpired) {
        quantumExpired = false;
        System.out.println("[HelloWorld] About to switch...");
        System.out.println("[HelloWorld] Permits: " + semaphore.availablePermits());
        OS.switchProcess(); // This will call stop() -> acquireUninterruptibly()
        System.out.println("[HelloWorld] Resumed! Permits: " + semaphore.availablePermits());
    }
}
}
