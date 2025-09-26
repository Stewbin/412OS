package os_simulator.userprograms;

import os_simulator.UserlandProcess;

public class HelloWorld extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
            System.out.println("Hello World");
            cooperate();
            try {
                Thread.sleep(50);
            } catch (InterruptedException e) {
            }
        }
    }

//    public HelloWorld() {
//        super();
//        name = "HelloWorld";
//    }
}
