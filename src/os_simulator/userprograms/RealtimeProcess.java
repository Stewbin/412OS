package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.Scheduler;
import os_simulator.UserlandProcess;

import java.util.Random;

public class RealtimeProcess extends UserlandProcess {
    @Override
    public void main() {
        final long SEED = 412;
        var rng = new Random(SEED);
        while (true) {
            System.out.print("[RealtimeProcess]\n");
            cooperate();
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
            }

            // sleep sometimes to avoid getting demoted
            if (rng.nextInt() < 0.5) {
                OS.Sleep((int) (0.5 * Scheduler.QUANTUM));
            }
        }
    }
}
