package os_simulator;

public class VirtualToPhysicalMapping {
    public int physicalPage;
    public int diskPage;

    public VirtualToPhysicalMapping() {
        physicalPage = -1;
        diskPage = -1;
    }
}
