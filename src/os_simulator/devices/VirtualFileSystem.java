package os_simulator.devices;

import os_simulator.Device;

import java.util.Arrays;
import java.util.Random;

public class VirtualFileSystem implements Device {
    // Devices
    private final RandomDevice random = new RandomDevice();
    private final FakeFileSystem ffs = new FakeFileSystem();

    private final int[] ids = new int[random.SLOTS + ffs.SLOTS]; // device-level ids
    private final Device[] devices = new Device[random.SLOTS + ffs.SLOTS];

    private Device strToDevice(final String str) {
        return switch (str) {
            case "random" -> random;
            case "file" -> ffs;
            default -> throw new IllegalStateException("Unexpected value: " + str);
        };
    }

    @Override
    public int Open(String s) {
        // call specified device's Open()
        var argv = s.split(" ", 2);
        assert argv.length == 2;

        var device = strToDevice(argv[0]);
        var id = device.Open(argv[1]);

        // store returned id in data array
        for (int i = 0; i < devices.length; i++) {
            if (devices[i] == null) {
                devices[i] = device;
                ids[i] = id;
                return i; // return index as 'new id'
            }
        }
        return -1; // no space for new device
    }

    @Override
    public void Close(int id) {
        devices[id].Close(id);
        ids[id] = -1;
        devices[id] = null;
    }

    @Override
    public byte[] Read(int id, int size) {
        return devices[id].Read(ids[id], size);
    }

    @Override
    public void Seek(int id, int to) {
        devices[id].Seek(ids[id], to);
    }

    @Override
    public int Write(int id, byte[] data) {
        return devices[id].Write(ids[id], data);
    }
}
