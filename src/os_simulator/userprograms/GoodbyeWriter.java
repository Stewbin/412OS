package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

/**
 * Read/Write/Close unopened file.
 */
public class GoodbyeWriter extends UserlandProcess {
    @Override
    public void main() {
        int invalidId = 2; // todo: handle unopened file ids that are valid subscripts
        var a = Math.random();
        if (a < 0.33) {
            var x = OS.Read(invalidId, 10);
        } else if (a < 0.66) {
            var y = OS.Write(invalidId, new byte[10]);
        } else {
            OS.Close(invalidId);
        }
    }
}
