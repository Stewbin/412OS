public class GoodbyeWorld extends UserlandProcess {

    @Override
    public void main() {
        while (true) {
            System.out.println("Goodbye World");
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

    //    @Override
//    public void run() {
//        System.out.println("[GoodbyeWorld] Finished construction");
//        System.out.println("[GoodbyeWorld] Stopping...");
//        super.run();
//    }

    @Override
    public void cooperate() {
        if (quantumExpired) {
            quantumExpired = false;
//            System.out.println("[GoodbyeWorld] Switching out");
            OS.switchProcess();
//            System.out.println("[GoodbyeWorld] Resumed");
        }
    }
}
