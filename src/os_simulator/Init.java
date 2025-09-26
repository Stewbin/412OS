package os_simulator;

import os_simulator.userprograms.*;

public class Init extends UserlandProcess {
    @Override
    public void main() {
//        OS.CreateProcess(new ImmobileProcess("RealtimeProcess"), OS.PriorityType.realtime);
//        OS.CreateProcess(new ImmobileProcess("InteractiveProcess"), OS.PriorityType.interactive);
//        OS.CreateProcess(new ImmobileProcess("BackgroundProcess"), OS.PriorityType.background);
        OS.CreateProcess(new HoarderProcess(), OS.PriorityType.realtime);
        OS.CreateProcess(new FastProcess(), OS.PriorityType.background);
//        OS.CreateProcess(new ShortProcess(), OS.PriorityType.background);
        OS.Exit();
    }
}
