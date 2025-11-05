package os_simulator.userprograms;

import os_simulator.Hardware;
import os_simulator.OS;
import os_simulator.UserlandProcess;

public class SegFaulter extends UserlandProcess {
    @Override
    public void main() {
        setThreadName(this.getClass().getSimpleName());
        while (true) {
            if (Math.random() < 0.5) {
                Hardware.Read(412);
            } else {
                Hardware.Write(412, (byte) 111);
            }
        }
    }
}
