public class PCB { // Process Control Block
    private static int nextPid = 1;
    public int pid;
    private OS.PriorityType priority;
    public final UserlandProcess ulp; // todo: change back to private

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
        ulp.requestStop();
    }

    /* calls UserLandProcess’ stop. Loops with Thread.sleep() until ulp.isStopped() is true.  */
    public void stop() {
        System.out.printf("[%s.PCB] Stopping... \n", ulp.getClass().getSimpleName());

        // consume permits and wait for process to cooperate
        while (!ulp.isStopped()) {
//           System.out.printf("(Permits left: %d)\n", ulp.semaphore.availablePermits());
           ulp.stop();
           try {
               Thread.sleep(50);
           } catch (InterruptedException e) {
               throw new RuntimeException(e);
           }
        }
        ulp.stop();
    }

    public boolean isDone() { /* calls userlandprocess’ isDone() */
        return ulp.isDone();
    }

    void start() { /* calls userlandprocess’ start() */
        ulp.start();
    }

    public void setPriority(OS.PriorityType newPriority) {
        priority = newPriority;
    }
}
