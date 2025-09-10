public class GoodbyeWorld extends UserlandProcess {

    @Override
    public void main() {
        while (true) {
//            System.out.println("Goodbye World");
            System.out.println("[GoodbyeWorld] Permits: " + semaphore.availablePermits());
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
//    static int instances = 0;
//    public GoodbyeWorld() {
//        super();
//        System.out.println("GW Instances: " + ++instances);
//    }
}
