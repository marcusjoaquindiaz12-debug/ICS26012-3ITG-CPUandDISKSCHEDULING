import java.util.List;

/** Output of a disk scheduling run. */
public class DiskResult {
    public final List<Integer> serviceOrder;  // requests in the order they are served
    public final List<Integer> path;          // every head position, incl. start, disk end and jump
    public final List<Integer> stepMovements; // |path[i] - path[i-1]| for each step
    public final int totalMovement;
    public final double averageSeek;          // totalMovement / number of requests

    public DiskResult(List<Integer> serviceOrder, List<Integer> path,
                      List<Integer> stepMovements, int totalMovement, double averageSeek) {
        this.serviceOrder = serviceOrder;
        this.path = path;
        this.stepMovements = stepMovements;
        this.totalMovement = totalMovement;
        this.averageSeek = averageSeek;
    }
}
