package os_simulator;

public class KernelMessage {
    public int purpose;
    public byte[] data;
    private int sender;
    public final int receiver;

    public KernelMessage(int purpose, byte[] data, int receiver) {
        this.purpose = purpose;
        this.data = data;
        this.receiver = receiver;
    }

    public KernelMessage(KernelMessage other, int sender) {
        this.purpose = other.purpose;
        this.data = other.data.clone();
        this.receiver = other.receiver;
        this.sender = sender;
    }

    @Override
    public String toString() {
        return String.format("{purpose: %d, from: %d, to: %d}", purpose, sender, receiver);
    }
}
