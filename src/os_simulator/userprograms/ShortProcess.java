package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

/**
 * Does something really quickly, then exit permanently.
 */
public class ShortProcess extends UserlandProcess {
    @Override
    public void main() {
        int i = 0;
        final int QUOTA = 10;
        while (true) {
            cooperate();
            if (i++ >= QUOTA) {
                OS.Exit();
            }
            System.out.println("[ShortProcess] Progress: " + i + "/" + QUOTA);
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
