package os_simulator.userprograms;

import os_simulator.KernelMessage;
import os_simulator.OS;
import os_simulator.UserlandProcess;

public class Ping extends UserlandProcess {
    public static final int RALLY = 0;
    public static final int KILL = -1;
    public static final int LIMIT = Byte.MAX_VALUE;
    public static final int COUNTER = 1; // define 2nd element to be the message counter

    @Override
    public void main() {
        final byte[] b = {4,1,2};
        int pingId = OS.GetPID();
        int pongId = OS.GetPidByName("Pong");
        KernelMessage km = new KernelMessage(RALLY,b, pongId);
        do {
            byte i = km.data[COUNTER]++;
            switch (km.purpose) {
                case RALLY: // respond to RALLY with RALLY, unless msg. count >= limit
                    System.out.printf("[Ping] from=%d, to=%d (%d)\n", pingId, pongId, i++);
                    OS.SendMessage(new KernelMessage(
                            i < LIMIT
                                    ? km.purpose
                                    : Ping.KILL,
                            km.data, pongId));
                    break;
                case KILL: // respond to KILL with KILL
                    System.out.println("[Ping] Terminating...");
                    OS.SendMessage(new KernelMessage(KILL, km.data, pongId));
                    OS.Exit();
                    break;
            }
            km = OS.WaitForMessage();
            if (km == null) {
                throw new RuntimeException("[Ping] Message received was null");
            }
            cooperate();
        } while (true);
    }
}
