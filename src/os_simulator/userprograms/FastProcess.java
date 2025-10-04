package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

/**
 * Does a task in less than a quantum's worth of time.
 * Should be promoted eventually.
 */
public class FastProcess extends UserlandProcess {
    @Override
    public void main() {
        int i = 0;
        final int QUOTA = 3;
        while (true) {
            System.out.println("[FastProcess] Progress: " + i + "/" + QUOTA);
            i++;
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
            cooperate();
            if (i >= QUOTA) {
                System.out.println("[FastProcess] Finished! Going to sleep...");
                OS.Sleep(500); // indefinite process
                i = 0;
            }
        }
    }
}
