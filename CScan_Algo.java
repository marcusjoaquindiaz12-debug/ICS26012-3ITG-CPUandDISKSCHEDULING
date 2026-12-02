package ALGO;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

/**
 * C-SCAN (Circular SCAN) disk scheduling.
 * Owner: Christian Ryly R. Tuggay
 *
 * Conventions (project spec 4.3):
 *  - Cylinders run 0..N-1.
 *  - The head travels to the PHYSICAL end of the disk, then jumps to the opposite end.
 *  - The return jump is counted in total head movement and shown in the path.
 *  - Duplicate requests are served consecutively (zero movement).
 *  - Average seek distance = total head movement / number of requests.
 *
 * The algorithm (schedule) does no input or output, so a GUI can call it directly.
 */
public class CScan_Algo {

    /** Output of one C-SCAN run. */
    public static class Result {
        public final List<Integer> serviceOrder;  // requests in the order they are served
        public final List<Integer> path;          // every head position, incl. start, disk end and jump
        public final List<Integer> stepMovements; // |path[i] - path[i-1]| for each step
        public final int totalMovement;
        public final double averageSeek;          // totalMovement / number of requests

        Result(List<Integer> serviceOrder, List<Integer> path,
               List<Integer> stepMovements, int totalMovement, double averageSeek) {
            this.serviceOrder = serviceOrder;
            this.path = path;
            this.stepMovements = stepMovements;
            this.totalMovement = totalMovement;
            this.averageSeek = averageSeek;
        }
    }

    /**
     * @param requests cylinder requests (duplicates allowed)
     * @param head     initial head position
     * @param diskSize number of cylinders N (cylinders run 0..N-1)
     * @param goingUp  initial direction (true = toward higher cylinders)
     * @throws IllegalArgumentException if the input is invalid
     */
    public static Result schedule(List<Integer> requests, int head, int diskSize, boolean goingRight) {
        validate(requests, head, diskSize);

        int last = diskSize - 1;
        List<Integer> sorted = new ArrayList<>(requests);
        Collections.sort(sorted);

        // "ahead" = requests the head meets first; "behind" = served after the jump.
        List<Integer> ahead = new ArrayList<>();
        List<Integer> behind = new ArrayList<>();
        if (goingRight) {
            for (int r : sorted) {
                if (r >= head) ahead.add(r); else behind.add(r);
            }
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
        int endCyl = goingRight ? last : 0;
        int jumpCyl = goingRight ? 0 : last;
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
        double avg = (double) total / requests.size();
        return new Result(order, path, steps, total, avg);
    }

    private static void validate(List<Integer> requests, int head, int diskSize) {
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

    // ---------------- console test (same style as the other modules) ----------------

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        int diskSize = readNumber(input, "Enter disk size (default 200): ", 1, 100000);
        List<Integer> requests = readRequests(input, diskSize);
        int head = readNumber(input, "Enter initial head position: ", 0, diskSize - 1);
        boolean goingUp = readDirection(input);

        Result r = schedule(requests, head, diskSize, goingUp);
        System.out.println("Seek sequence: " + r.serviceOrder);
        System.out.println("Path:          " + r.path);
        System.out.println("Movements:     " + r.stepMovements);
        System.out.println("Total head movement= " + r.totalMovement);
        System.out.println("Average seek distance= " + r.averageSeek);
    }

    private static List<Integer> readRequests(Scanner input, int diskSize) {
        while (true) {
            System.out.print("Enter request queue (numbers separated by spaces or commas): ");
            String text = input.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println("Invalid input: request queue cannot be empty.");
                continue;
            }
            List<Integer> list = new ArrayList<>();
            boolean ok = true;
            for (String token : text.split("[,\\s]+")) {
                try {
                    int v = Integer.parseInt(token);
                    if (v < 0 || v >= diskSize) {
                        System.out.println("Invalid input: " + v + " is outside 0.." + (diskSize - 1) + ".");
                        ok = false;
                        break;
                    }
                    list.add(v);
                } catch (NumberFormatException e) {
                    System.out.println("Invalid input: \"" + token + "\" is not a whole number.");
                    ok = false;
                    break;
                }
            }
            if (ok) return list;
        }
    }

    private static boolean readDirection(Scanner input) {
        while (true) {
            System.out.print("Enter direction (R = right, L = left): ");
            String text = input.nextLine().trim().toUpperCase();
            if (text.equals("R")) return true;
            if (text.equals("L")) return false;
            System.out.println("Invalid input: enter R or L.");
        }
    }

    private static int readNumber(Scanner input, String message, int min, int max) {
        while (true) {
            System.out.print(message);
            String text = input.nextLine().trim();
            if (text.isEmpty()) {
                System.out.println("Invalid input: value cannot be empty.");
                continue;
            }
            int number;
            try {
                number = Integer.parseInt(text);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter a whole number.");
                continue;
            }
            if (number < 0) {
                System.out.println("Invalid input: value cannot be negative.");
            } else if (number < min || number > max) {
                System.out.println("Invalid input: value must be from " + min + " to " + max + ".");
            } else {
                return number;
            }
        }
    }
}
