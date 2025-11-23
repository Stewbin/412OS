package os_simulator;

public class Hardware {
    public static final int NUM_PAGES = 150, PAGE_SIZE = 1024; // todo: change NUM_PAGES back to 1024
    private final static byte[] PHYSICAL_MEMORY = new byte[NUM_PAGES * PAGE_SIZE]; // 1 MB
    final static int[][] TLB = {{-1, 67}, {-1, -1}};
    static final int VIRTUAL_COL = 0, PHYSICAL_COL = 1;

    public static byte ReadMemory(int virtualAddress) {
        return PHYSICAL_MEMORY[getPhysicalAddress(virtualAddress)];
    }

    public static void WriteMemory(int virtualAddress, byte value) {
        PHYSICAL_MEMORY[getPhysicalAddress(virtualAddress)] = value;
    }

    private static int getPhysicalAddress(int virtualAddress) {
        // look in TLB
        int physicalAddress;
        int virtualPage = virtualAddress / PAGE_SIZE;
        int offset = virtualAddress % PAGE_SIZE;
        int physicalPage = findInTLB(virtualPage);

        if (physicalPage == -1) {
            // address not in TLB, look in page table
            OS.GetMapping(virtualPage);
        }

        physicalPage = findInTLB(virtualPage);
        physicalAddress = physicalPage * PAGE_SIZE + offset;
        return physicalAddress;
    }

    private static int findInTLB(int virtualPage) {
        if (virtualPage == TLB[0][VIRTUAL_COL]) {
            return TLB[0][PHYSICAL_COL];
        } else if (virtualPage == TLB[1][VIRTUAL_COL]) {
            return TLB[1][PHYSICAL_COL];
        }
        return -1;
    }

    public static void PlaceInTLB(int virtualPage, int physicalPage, int row) {
        TLB[row][VIRTUAL_COL] = virtualPage;
        TLB[row][PHYSICAL_COL] = physicalPage;
    }

    public static void ClearTLB() {
        TLB[0][VIRTUAL_COL] = -1;
        TLB[0][PHYSICAL_COL] = -1;
        TLB[1][VIRTUAL_COL] = -1;
        TLB[1][PHYSICAL_COL] = -1;
    }

    public static byte[] GetPhysicalMemory() {
        return PHYSICAL_MEMORY;
    }
}
