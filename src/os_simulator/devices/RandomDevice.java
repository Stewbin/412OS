package os_simulator.devices;

import os_simulator.Device;

import java.util.Arrays;
import java.util.Random;

public class RandomDevice implements Device {

    public final int SLOTS = 10;
    private final Random[] rngs = new Random[SLOTS];

    @Override
    public int Open(String seed) {
        for (int i = 0; i < rngs.length; i++) {
            if (rngs[i] == null) {
                rngs[i] = new Random(Integer.parseInt(seed));
                return i;
            }
        }
        return -1; // no more space for devices
    }

    @Override
    public void Close(int id) {
        try {
            rngs[id] = null;
        }
        catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot close unopened file");
        }
    }

    @Override
    public byte[] Read(int id, int size) {
        byte[] retVal = new byte[size];
        try {
            rngs[id].nextBytes(retVal);
        }
        catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot read unopened file");
        }
        return retVal;
    }

    @Override
    public void Seek(int id, int to) {
        try {
            rngs[id].nextBytes(new byte[to]);
            // do nothing with returned bytes
        }catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot seek unopened file");
        }
    }

    @Override
    public int Write(int id, byte[] data) {
        return 0; // do nothing; writing doesn't make sense
    }
}
