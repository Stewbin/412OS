package os_simulator;

import os_simulator.userprograms.*;

public class Init extends UserlandProcess {
    @Override
    public void main() {
//        testPriorityScheduler();
//        testRandomDevice();
        OS.CreateProcess(new GoodbyeWriter(), OS.PriorityType.interactive);
        OS.Exit();
    }

    private void testPriorityScheduler() {
        OS.CreateProcess(new ImmobileProcess("RealtimeProcess"), OS.PriorityType.realtime);
        OS.CreateProcess(new ImmobileProcess("InteractiveProcess"), OS.PriorityType.interactive);
        OS.CreateProcess(new ImmobileProcess("BackgroundProcess"), OS.PriorityType.background);
        OS.CreateProcess(new HoarderProcess(), OS.PriorityType.realtime);
        OS.CreateProcess(new FastProcess(), OS.PriorityType.background);
        OS.CreateProcess(new ShortProcess(), OS.PriorityType.background);
    }

    private void testRandomDevice() {
        OS.CreateProcess(new RNG(), OS.PriorityType.realtime);
        OS.CreateProcess(new RNG(), OS.PriorityType.realtime);
        OS.CreateProcess(new RNG(), OS.PriorityType.realtime);
    }

    private void testFileSystem() {
        OS.CreateProcess(new HelloWriter(), OS.PriorityType.realtime);
        OS.CreateProcess(new HelloWriter(), OS.PriorityType.realtime);
        OS.CreateProcess(new HelloWriter(), OS.PriorityType.realtime);
    }
}
