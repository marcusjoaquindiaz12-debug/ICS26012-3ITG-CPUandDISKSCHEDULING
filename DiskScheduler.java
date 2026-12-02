import java.util.List;

/** Shared interface for all disk scheduling algorithms (agree on this with your Leader in Week 11). */
public interface DiskScheduler {
    String getName();

    /**
     * @param requests  cylinder requests (duplicates allowed)
     * @param head      initial head position
     * @param diskSize  number of cylinders N (cylinders run 0..N-1)
     * @param goingUp   initial direction (true = toward higher cylinders)
     */
    DiskResult schedule(List<Integer> requests, int head, int diskSize, boolean goingUp);
}
