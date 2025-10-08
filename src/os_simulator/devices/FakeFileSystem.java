package os_simulator.devices;

import os_simulator.Device;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.RandomAccessFile;

public class FakeFileSystem implements Device {
    public final int SLOTS = 10;
    private final RandomAccessFile[] files = new RandomAccessFile[SLOTS];

    @Override
    public int Open(String filename) {
        if (filename == null || filename.isEmpty()) {
            throw new IllegalArgumentException("filename cannot be null or empty");
        }
        for (int i = 0; i < files.length; i++) {
            if (files[i] == null) {
                try {
                    files[i] = new RandomAccessFile(filename, "rw");
                } catch (FileNotFoundException e) {
                    throw new RuntimeException(e);
                }
                return i;
            }
        }
        return -1; // no more space for devices
    }

    @Override
    public void Close(int id) {
        try {
            files[id].close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot close unopened file");
        }
    }

    @Override
    public byte[] Read(int id, int size) {
        byte[] b = new byte[size];
        try {
            if (files[id].read(b) == -1)
                System.out.println("EOF reached.");
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot read unopened file");
        }
        return b;
    }

    @Override
    public void Seek(int id, int to) {
        try {
            files[id].seek(to);
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot seek unopened file");
        }
    }

    @Override
    public int Write(int id, byte[] data) {
        try {
            files[id].write(data);
        } catch (IOException e) {
            return -1;
        } catch (ArrayIndexOutOfBoundsException e) {
            throw new RuntimeException("Cannot write to unopened file");
        }
        return 0;
    }
}
