import os_simulator.UserlandProcess;

class Scratch {
    public static void main(String[] args) {
        var p = new UserlandProcess() {
            @Override
            public void main() {
                System.out.println("(After) Permits: " + availablePermits());
                assert availablePermits() == 0;
            }
        };
        p.start();
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}