package os_simulator;

public class Main {
    public static void main(String[] args) {
        OS.Startup(new Init());
        System.out.println("<<<END OF static void main()>>>");
    }
}
