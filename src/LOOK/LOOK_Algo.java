// LOOK Disk Scheduling
// Owner: Ibañez, Katherine M.

package LOOK;

import java.util.*;

public class LOOK_Algo {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        System.out.println("LOOK Disk Scheduling");

        while (true) {
            try {
                System.out.print("Enter requests (separated by spaces): ");
                String text = input.nextLine().trim();
                if (text.isEmpty())
                    throw new IllegalArgumentException("Enter at least one request.");

                List<Integer> requests = new ArrayList<>();
                for (String number : text.split("\\s+"))
                    requests.add(Integer.valueOf(number));

                System.out.print("Disk size (Enter for 200): ");
                String size = input.nextLine().trim();
                int diskSize = 200;
                if (!size.isEmpty())
                    diskSize = Integer.parseInt(size);

                System.out.print("Initial head: ");
                int head = Integer.parseInt(input.nextLine().trim());
                System.out.print("Direction (LEFT or RIGHT): ");
                String direction = input.nextLine().trim();

                validateInput(requests, head, diskSize, direction);
                printMovements(head, scheduleLOOK(requests, head, direction));
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter valid whole numbers. Try again.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Try again.");
            } catch (NoSuchElementException e) {
                return;
            }
        }
    }

    public static void validateInput(List<Integer> requests, int head, int diskSize, String direction) {
        if (diskSize <= 0)
            throw new IllegalArgumentException("Disk size must be positive.");
        if (head < 0 || head >= diskSize)
            throw new IllegalArgumentException("Head must be from 0 to " + (diskSize - 1) + ".");
        if (requests.isEmpty())
            throw new IllegalArgumentException("Enter at least one request.");
        for (int request : requests) {
            if (request < 0 || request >= diskSize)
                throw new IllegalArgumentException("Invalid request: " + request + ". Valid range: 0 to " + (diskSize - 1) + ".");
        }
        if (!direction.equalsIgnoreCase("LEFT") && !direction.equalsIgnoreCase("RIGHT"))
            throw new IllegalArgumentException("Direction must be LEFT or RIGHT.");
    }

    // Separate, sort, and combine requests according to direction.
    public static List<Integer> scheduleLOOK(List<Integer> requests, int head, String direction) {
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();
        List<Integer> order = new ArrayList<>();

        for (int request : requests) {
            if (request < head)
                left.add(request);
            else if (request > head)
                right.add(request);
            else
                order.add(request); // Serve requests at the head first.
        }

        left.sort(Collections.reverseOrder());
        Collections.sort(right);

        if (direction.equalsIgnoreCase("RIGHT")) {
            order.addAll(right);
            order.addAll(left);
        } else {
            order.addAll(left);
            order.addAll(right);
        }
        return order;
    }

    public static void printMovements(int head, List<Integer> order) {
        System.out.print("\nSeek sequence: " + head);
        for (int next : order)
            System.out.print(" -> " + next);

        System.out.println("\n\nFrom -> To : Movement");
        long total = 0;

        for (int next : order) {
            int distance = Math.abs(next - head);
            System.out.println(head + " -> " + next + " : " + distance);
            total += distance;
            head = next;
        }

        System.out.println("Total head movement: " + total);
        System.out.printf("Average seek distance: %.2f%n", (double) total / order.size());
    }
}
