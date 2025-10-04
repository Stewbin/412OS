package os_simulator.userprograms;

import os_simulator.UserlandProcess;

/**
 * Never sleeps.
 * Should be demoted eventually.
 */
public class HoarderProcess extends UserlandProcess {
    public HoarderProcess() {
        super();
    }

    @Override
    public void main() {
        while (true) {
            System.out.println("[HoarderProcess]");
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            cooperate();
        }
    }
}
