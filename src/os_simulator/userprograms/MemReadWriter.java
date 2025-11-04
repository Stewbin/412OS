package os_simulator.userprograms;

import os_simulator.Hardware;
import os_simulator.OS;
import os_simulator.UserlandProcess;

public class MemReadWriter extends UserlandProcess {
    static int instances = 1;
    String name = this.getClass().getSimpleName() + " (" + instances++ + ")";
    @Override
    public void main() {
        setThreadName(name);
        randArray(1);
        randArray(2);
        randArray(3);
        OS.Exit();
    }

    private void randArray(int pages) {
        int size = pages * Hardware.PAGE_SIZE;

        // generate random bytes
        int id = OS.Open("random 412");
        byte[] bytes = OS.Read(id, size);

        // allocate equal amount of bytes
        int a = OS.AllocateMemory(size);
        System.out.println("a = " + a);

        for (int i = 0; i < bytes.length; i++) {
            // write the random to memory
            Hardware.Write(a + i, bytes[i]);
            cooperate();
            if (bytes[i] != Hardware.Read(a + i)) {
                throw new RuntimeException("Memory written incorrectly (actual: " + bytes[i]
                        + ", expected: " + Hardware.Read(a + i));
            }
            cooperate();
        }
        System.out.printf("[%s] All good!\n", name);
    }
}
