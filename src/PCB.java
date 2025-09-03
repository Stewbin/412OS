public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    private UserlandProcess ulp;

    PCB(UserlandProcess up, OS.PriorityType priority) {
        pid = nextPid++;
        this.ulp = up;
    }

    public String getName() {
        return null;
    }

    OS.PriorityType getPriority() {
        return priority;
    }

    public void requestStop() {
    }

    /* calls UserLandProcess’ stop. Loops with Thread.sleep() until ulp.isStopped() is true.  */
    public void stop() {
       while (!ulp.isStopped()) {
           ulp.stop();
           try {
               Thread.sleep(50);
           } catch (InterruptedException e) {
               throw new RuntimeException(e);
           }
       }
    }

    public boolean isDone() { /* calls userlandprocess’ isDone() */
        return ulp.isDone();
    }

    void start() { /* calls userlandprocess’ start() */
    }

    public void setPriority(OS.PriorityType newPriority) {
        priority = newPriority;
    }
}
