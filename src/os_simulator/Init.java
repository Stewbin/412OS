package os_simulator;

import os_simulator.userprograms.*;

public class Init extends UserlandProcess {
    @Override
    public void main() {
//        testPriorityScheduler();
//        testRandomDevice();
//        testFileSystem();
//        testNameToPID();
//        testPingPong();
//        testMMU();
        testDemandPaging();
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
        OS.CreateProcess(new GoodbyeWriter(), OS.PriorityType.interactive);
    }

    private void testNameToPID() {
        int currentPID = OS.GetPID();
        var thisName = this.getClass().getSimpleName();
        int thisPID = OS.GetPidByName(thisName);
        System.out.println("[" + thisName + "] thisPID = " + thisPID + ", currentPID = " + currentPID);
        assert thisPID == currentPID;

        var up = new ImmobileProcess("test");
        int pid = OS.CreateProcess(up, OS.PriorityType.realtime);
        var upName = up.getClass().getSimpleName();
        var retName = OS.GetPidByName(upName);
        assert pid == retName;
    }

    private void testPingPong() {
        OS.CreateProcess(new Ping(), OS.PriorityType.realtime);
        OS.CreateProcess(new Pong(), OS.PriorityType.realtime);
    }

    private void testMMU() {
        OS.CreateProcess(new MemReadWriter(), OS.PriorityType.realtime);
        OS.CreateProcess(new MemReadWriter(), OS.PriorityType.realtime);
        OS.CreateProcess(new MemReadWriter(), OS.PriorityType.realtime);
        OS.CreateProcess(new SegFaulter(), OS.PriorityType.realtime);
        OS.CreateProcess(new SegFaulter(), OS.PriorityType.realtime);
        OS.CreateProcess(new MemHoleMaker(), OS.PriorityType.realtime);
        OS.CreateProcess(new MemHoleMaker(), OS.PriorityType.realtime);
        OS.CreateProcess(new MemHoleMaker(), OS.PriorityType.realtime);
        testDoubleFreeing();
    }

    private void testDoubleFreeing() {
        int p = OS.AllocateMemory(Hardware.PAGE_SIZE);
        assert OS.FreeMemory(p, Hardware.PAGE_SIZE);
        assert !OS.FreeMemory(p, Hardware.PAGE_SIZE);
    }

    private void testDemandPaging() {
        for (int i = 0; i < 20; i++) {
            OS.CreateProcess(new Piggy(100 * Hardware.PAGE_SIZE), OS.PriorityType.realtime);
        }
    }
}
