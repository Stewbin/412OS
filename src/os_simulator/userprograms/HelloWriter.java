package os_simulator.userprograms;

import os_simulator.OS;
import os_simulator.UserlandProcess;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public class HelloWriter extends UserlandProcess {
    private static int instances = 0;

    @Override
    public void main() {
        instances++;
        int fp = OS.Open("file hello-worldz");
        for (int i = 0; i < 412; i++) {
            // write 412 hw's to file
            OS.Write(fp, ("Hello World " + i + "\n").getBytes(StandardCharsets.UTF_8));
        }

        // read LIMIT chars
        final int LIMIT = 16;
        var s = Arrays.toString(OS.Read(fp, LIMIT));
        System.out.printf("[%s (%d)] (before) %s\n", this.getClass().getSimpleName(), instances, s);

        // move forward file pointer
        OS.Seek(fp, 412);

        // read again
        s = Arrays.toString(OS.Read(fp, LIMIT));
        System.out.printf("[%s (%d)] (after) %s\n", this.getClass().getSimpleName(), instances, s);

        // close
        OS.Close(fp);
    }
}
