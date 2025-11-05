package os_simulator.userprograms;

import os_simulator.Hardware;
import os_simulator.OS;
import os_simulator.UserlandProcess;

import java.util.ArrayList;

/**
 * Allocates more than once.
 */
public class MemHoleMaker extends UserlandProcess {
    static int instances = 1;
    String name = this.getClass().getSimpleName() + " (" + (instances++) + ")";

    @Override
    public void main() {
        setThreadName(name);
        var pointers = new ArrayList<Integer[]>();
        do {
            int n = (int) (Math.random() * 20) * Hardware.PAGE_SIZE;
            int a = OS.AllocateMemory(n);
            if (a == -1) continue;
            pointers.add(new Integer[]{a, n});
            cooperate();
        } while (pointers.size() < 10);

        System.out.println("[" + name + "] pointers = " + pointers.stream()
                .map(an -> "[%d, %d]".formatted(an[0], an[1]))
                .toList()
        );

        // free pointers in random order
        while (!pointers.isEmpty()) {
            int i = (int) (Math.random() * pointers.size());
            var an = pointers.remove(i);
            int a = an[0], n = an[1];
            System.out.printf("[%s] Freeing: [%d,%d]\n", name, a, n);
            if (!OS.FreeMemory(a, n)) throw new RuntimeException("FreeMemory failed");
            cooperate();
        }
        System.out.printf("[%s] Success!%n\n", name);
        OS.Exit();
    }
}
