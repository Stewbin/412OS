package os_simulator.userprograms;

import os_simulator.UserlandProcess;

public class GoodbyeWorld extends UserlandProcess {

    @Override
    public void main() {
        while (true) {
            System.out.println("Goodbye World");
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }

//    public GoodbyeWorld() {
//        super();
//        name = "GoodbyeWorld";
//    }
}
