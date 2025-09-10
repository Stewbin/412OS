public class HelloWorld extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
            System.out.println("Hello World");
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
            }
        }
    }

//    @Override
//    public void run() {
//        System.out.println("[HelloWorld] Finished construction");
//        System.out.println("[HelloWorld] Stopping...");
//        super.run();
//    }

    @Override
    public void cooperate() {
        if (quantumExpired) {
//            System.out.println("[HelloWorld] Switching out");
            quantumExpired = false;
            OS.switchProcess();
//            System.out.println("[HelloWorld] Resumed");
        }
    }
}
