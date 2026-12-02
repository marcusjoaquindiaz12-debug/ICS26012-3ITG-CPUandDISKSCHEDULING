import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * C-SCAN (Circular SCAN) disk scheduling.
 * Owner: Christian Ryly R. Tuggay
 *
 * Conventions (per project spec 4.3):
 *  - Cylinders run 0..N-1.
 *  - Head travels to the PHYSICAL end of the disk, then jumps to the opposite end.
 *  - The return jump is counted in total head movement and shown in the path.
 *  - Duplicate requests are served consecutively (zero movement).
 *  - Average seek distance = total head movement / number of requests.
 */
public class CScanScheduler implements DiskScheduler {

    @Override
    public String getName() {
        return "C-SCAN";
    }

    @Override
    public DiskResult schedule(List<Integer> requests, int head, int diskSize, boolean goingUp) {
        validate(requests, head, diskSize);

        int last = diskSize - 1;
        List<Integer> sorted = new ArrayList<>(requests);
        Collections.sort(sorted);

        // "ahead" = requests the head meets first; "behind" = served after the jump.
        List<Integer> ahead = new ArrayList<>();
        List<Integer> behind = new ArrayList<>();
        if (goingUp) {
            for (int r : sorted) {
                if (r >= head) ahead.add(r); else behind.add(r);
            }
            // both lists already ascending
        } else {
            for (int i = sorted.size() - 1; i >= 0; i--) {   // descending
                int r = sorted.get(i);
                if (r <= head) ahead.add(r); else behind.add(r);
            }
        }

        List<Integer> order = new ArrayList<>();
        List<Integer> path = new ArrayList<>();
        path.add(head);

        for (int r : ahead) {
            order.add(r);
            path.add(r);
        }

        // Travel to the physical end, then jump to the other end.
        int endCyl = goingUp ? last : 0;
        int jumpCyl = goingUp ? 0 : last;
        if (path.get(path.size() - 1) != endCyl) path.add(endCyl);
        if (!behind.isEmpty()) {
            path.add(jumpCyl);
            for (int r : behind) {
                order.add(r);
                path.add(r);
            }
        }

        List<Integer> steps = new ArrayList<>();
        int total = 0;
        for (int i = 1; i < path.size(); i++) {
            int d = Math.abs(path.get(i) - path.get(i - 1));
            steps.add(d);
            total += d;
        }
        double avg = requests.isEmpty() ? 0 : (double) total / requests.size();
        return new DiskResult(order, path, steps, total, avg);
    }

    private void validate(List<Integer> requests, int head, int diskSize) {
        if (requests == null || requests.isEmpty())
            throw new IllegalArgumentException("Request queue is empty.");
        if (diskSize <= 0)
            throw new IllegalArgumentException("Disk size must be greater than 0.");
        if (head < 0 || head >= diskSize)
            throw new IllegalArgumentException("Head must be between 0 and " + (diskSize - 1) + ".");
        for (int r : requests)
            if (r < 0 || r >= diskSize)
                throw new IllegalArgumentException("Request " + r + " is outside 0.." + (diskSize - 1) + ".");
    }

    /** Quick check: textbook example. Expected total = 382 for N=200, head=53, going up. */
    public static void main(String[] args) {
        DiskResult r = new CScanScheduler().schedule(
                List.of(98, 183, 37, 122, 14, 124, 65, 67), 53, 200, true);
        System.out.println("Order: " + r.serviceOrder);
        System.out.println("Path:  " + r.path);
        System.out.println("Steps: " + r.stepMovements);
        System.out.println("Total: " + r.totalMovement + "  Avg: " + r.averageSeek);
    }
}
