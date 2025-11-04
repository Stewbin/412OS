package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

/**
 * Allocates more than once.
 */
public class MemExtender extends UserlandProcess {
    @Override
    public void main() {
        setThreadName(this.getClass().getSimpleName());
        int numBytes = 1;
        while (numBytes != 0) {
            numBytes = (int) (Math.random() * 10);
            OS.AllocateMemory(numBytes);
        }
        OS.Exit();
    }
}
