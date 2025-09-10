public class IdleProcess extends UserlandProcess {
    @Override
    public void main() {
        while (true) {
            try {
//                System.out.println("[Idle]");
                cooperate();
                Thread.sleep(50);
            } catch (Exception e) {
            }
        }
    }
}
