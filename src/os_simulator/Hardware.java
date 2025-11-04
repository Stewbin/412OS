package os_simulator;

public class Hardware {
    public static final int NUM_PAGES = 1024, PAGE_SIZE = 1024;
    private final static byte[] PHYSICAL_MEMORY = new byte[NUM_PAGES * PAGE_SIZE]; // 1 MB
    final static int[][] TLB = {{-1, -1}, {-1, -1}};
    static final int VIRTUAL_COL = 0, PHYSICAL_COL = 1;

    public static byte Read(int address) {
        return PHYSICAL_MEMORY[getPhysicalAddress(address)];
    }

    public static void Write(int address, byte value) {
        PHYSICAL_MEMORY[getPhysicalAddress(address)] = value;
    }

    private static int getPhysicalAddress(int virtualAddress) {
        // look in TLB
        int physicalAddress;
        int virtualPage = virtualAddress / PAGE_SIZE;
        int offset = virtualAddress % PAGE_SIZE;
        int physicalPage = findInTLB(virtualPage);

        if (physicalPage == -1) {
            // address not in TLB, look in page table
            System.out.println("virtualAddress = " + virtualAddress);
            OS.GetMapping(virtualPage);
        }

        physicalPage = findInTLB(virtualPage);
        physicalAddress = physicalPage * PAGE_SIZE + offset;
        return physicalAddress;
    }

    private static int findInTLB(int virtualPage) {
        if (virtualPage == TLB[VIRTUAL_COL][0]) {
            return TLB[PHYSICAL_COL][0];
        } else if (virtualPage == TLB[VIRTUAL_COL][1]) {
            return TLB[PHYSICAL_COL][1];
        }
        return -1;
    }

    public static void PlaceInTLB(int virtualPage, int physicalPage, int row) {
        System.out.println("[Hardware] New mapping added: virtual=" + virtualPage + ", physical=" + physicalPage + ", row=" + row);
        TLB[VIRTUAL_COL][row] = virtualPage;
        TLB[PHYSICAL_COL][row] = physicalPage;
    }

    public static void ClearTLB() {
        TLB[VIRTUAL_COL][0] = -1;
        TLB[PHYSICAL_COL][0] = -1;
        TLB[VIRTUAL_COL][1] = -1;
        TLB[PHYSICAL_COL][1] = -1;
    }
}
