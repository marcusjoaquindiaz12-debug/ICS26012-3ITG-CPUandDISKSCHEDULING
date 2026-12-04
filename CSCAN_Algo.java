// C-SCAN Disk Scheduling
// Owner: Tuggay, Christian Ryly R.

package CSCAN;

import java.util.*;

public class CSCAN_Algo {

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("C-SCAN Disk Scheduling");

        while (true) {
            try {
                System.out.print("Enter requests (separated by spaces): ");
                String text = input.nextLine().trim();

                if (text.isEmpty())
                    throw new IllegalArgumentException("Enter at least one request.");

                List<Integer> requests = new ArrayList<>();

                for (String number : text.split("\\s+"))
                    requests.add(Integer.parseInt(number));

                System.out.print("Disk size (Enter for 200): ");
                String size = input.nextLine().trim();
                int diskSize = size.isEmpty() ? 200 : Integer.parseInt(size);

                System.out.print("Initial head: ");
                int head = Integer.parseInt(input.nextLine().trim());

                System.out.print("Direction (LEFT or RIGHT): ");
                String direction = input.nextLine().trim();

                validateInput(requests, head, diskSize, direction);
                List<Integer> path = scheduleCSCAN(requests, head, diskSize, direction);
                printMovements(head, path, requests.size());

                break;

            } catch (NumberFormatException e) {
                System.out.println("Please enter valid whole numbers. Try again.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage() + " Try again.");
            }
        }

        input.close();
    }

    public static void validateInput(List<Integer> requests, int head,
            int diskSize, String direction) {

        if (diskSize <= 0)
            throw new IllegalArgumentException("Disk size must be positive.");

        if (head < 0 || head >= diskSize)
            throw new IllegalArgumentException(
                    "Head must be from 0 to " + (diskSize - 1) + ".");

        if (requests.isEmpty())
            throw new IllegalArgumentException("Enter at least one request.");

        for (int request : requests) {
            if (request < 0 || request >= diskSize)
                throw new IllegalArgumentException(
                        "Invalid request: " + request
                        + ". Valid range: 0 to " + (diskSize - 1) + ".");
        }

        if (!direction.equalsIgnoreCase("LEFT")
                && !direction.equalsIgnoreCase("RIGHT"))
            throw new IllegalArgumentException(
                    "Direction must be LEFT or RIGHT.");
    }

    public static List<Integer> scheduleCSCAN(List<Integer> requests,
            int head, int diskSize, String direction) {

        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();
        List<Integer> order = new ArrayList<>();

        int last = diskSize - 1;

        for (int request : requests) {
            if (request < head)
                left.add(request);
            else if (request > head)
                right.add(request);
            else
                order.add(request);
        }

        Collections.sort(left);
        Collections.sort(right);

        if (direction.equalsIgnoreCase("RIGHT")) {
            order.addAll(right);

            if (!left.isEmpty()) {
                if (order.isEmpty() || order.get(order.size() - 1) != last)
                    order.add(last);

                order.add(0);
                order.addAll(left);
            } else if (!order.isEmpty()
                    && order.get(order.size() - 1) != last) {
                order.add(last);
            }

        } else {
            Collections.reverse(left);
            Collections.reverse(right);

            order.addAll(left);

            if (!right.isEmpty()) {
                if (order.isEmpty() || order.get(order.size() - 1) != 0)
                    order.add(0);

                order.add(last);
                order.addAll(right);
            } else if (!order.isEmpty() && order.get(order.size() - 1) != 0) {
                order.add(0);
            }
        }

        return order;
    }

    public static void printMovements(int head, List<Integer> path,
            int numberOfRequests) {

        System.out.print("\nSeek Sequence:\n");

        System.out.print(head);

        for (int next : path) {
            System.out.print(" -> " + next);
        }
        
        System.out.print("\n\nHead Movements:\n\n");

        System.out.printf("%-11s %-11s %-10s%n",
                "From", "To", "Movement");

        System.out.println("------------------------------------------");

        long total = 0;

        for (int next : path) {
            int distance = Math.abs(next - head);

            System.out.printf("%-11d %-11d %-10d%n",
                    head, next, distance);

            total += distance;
            head = next;
        }

        System.out.println("------------------------------------------");

        System.out.printf("%-25s: %d%n",
                "Total Head Movement", total);

        System.out.printf("%-25s: %.2f%n",
                "Average Seek Distance",
                (double) total / numberOfRequests);
    }
}
