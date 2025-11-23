package os_simulator.userprograms;

import os_simulator.Hardware;
import os_simulator.OS;
import os_simulator.UserlandProcess;

public class Piggy extends UserlandProcess {
    static int instances = 1;
    String name = this.getClass().getSimpleName() + "-" + instances++;
    int allocation;

    public Piggy(int allocation) {
        this.allocation = allocation;
        setThreadName(name);
    }

    @Override
    public void main() {
        int a = OS.AllocateMemory(allocation);
        if (a == -1) throw new RuntimeException("[%s] Allocation failed".formatted(name));
        byte actual, expected = 4 + 1 + 2;
        for (int i = 0; i < allocation; i++) {
            Hardware.WriteMemory(a + i, expected);
            cooperate();
        }

        int offset = (int) (allocation * Math.random()); // read random byte
        Hardware.WriteMemory(a + offset, expected);
        if (expected != (actual = Hardware.ReadMemory(offset))) {
            throw new RuntimeException(
                    "Written and Read memory don't match\nExpected: %d, Actual: %d"
                            .formatted(expected, actual)
            );
        }
        System.out.printf("[%s] Success!\n", name);
        OS.Exit();
    }
}
