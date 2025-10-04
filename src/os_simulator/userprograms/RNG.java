package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

import java.util.Arrays;

public class RNG extends UserlandProcess {
    private static int instances = 0;

    @Override
    public void main() {
        instances++;
        int rngP = OS.Open("random 412");

        byte[] x = OS.Read(rngP, Integer.BYTES);
        System.out.printf("[%s (%d)] Random Numbers (before): %s\n", this.getClass().getSimpleName(), instances, Arrays.toString(x));
        assert x != null;
        assert x.length == Integer.BYTES;

        OS.Seek(rngP, 412);
        x = OS.Read(rngP, Integer.BYTES);
        System.out.printf("[%s (%d)] Random Numbers (after): %s\n", this.getClass().getSimpleName(), instances, Arrays.toString(x));

        if (OS.Write(rngP, x) != 0) {
            throw new RuntimeException("Error writing to RandomDevice");
        }

        OS.Close(rngP);
    }
}
