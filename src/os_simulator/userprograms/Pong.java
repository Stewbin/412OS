package os_simulator.userprograms;

import os_simulator.KernelMessage;
import os_simulator.OS;
import os_simulator.UserlandProcess;

public class Pong extends UserlandProcess {
    @Override
    public void main() {
        int pongId = OS.GetPID();
        int pingId = OS.GetPidByName("Ping");
        do {
            var km = OS.WaitForMessage();
            if (km == null) {
                throw new RuntimeException("[Pong] Message received was null");
            }
            byte i = km.data[Ping.COUNTER]++;
            switch (km.purpose) {
                case Ping.RALLY: // respond to RALLY with RALLY, unless msg count >= limit
                    System.out.printf("[Pong] from=%d, to=%d (%d)\n", pongId, pingId, i);
                    OS.SendMessage(new KernelMessage(
                            i < Ping.LIMIT
                                    ? km.purpose
                                    : Ping.KILL,
                            km.data, pingId));
                    break;
                case Ping.KILL: // respond to KILL with KILL
                    System.out.println("[Pong] Terminating...");
                    OS.SendMessage(new KernelMessage(km.purpose, km.data, pingId));
                    OS.Exit();
                    break;
            }
            cooperate();
        } while (true);
    }
}
