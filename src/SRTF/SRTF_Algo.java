/*
 * Shortest Remaining Time First (SRTF) - preemptive CPU scheduling
 * Owner: Marcus Diaz
 */
package SRTF;

import java.util.ArrayList;
import java.util.Scanner;

public class SRTF_Algo {

    // Process
    static class Process {
        int pid, arrival, burst;
        int remaining;
        int firstStart = -1;
        int completion;

        Process(int pid, int arrival, int burst) {
            this.pid = pid;
            this.arrival = arrival;
            this.burst = burst;
            this.remaining = burst;
        }
    }

    // SRTF Scheduling
    static ArrayList<String> schedule(Process[] p) {
        ArrayList<String> timeline = new ArrayList<>();
        int time = 0;
        int finished = 0;

        while (finished < p.length) {

            int best = -1;
            for (int i = 0; i < p.length; i++) {
                boolean ready = p[i].arrival <= time && p[i].remaining > 0;
                if (!ready) continue;

                if (best == -1
                        || p[i].remaining < p[best].remaining
                        || (p[i].remaining == p[best].remaining && p[i].arrival < p[best].arrival)) {
                    best = i;
                }
            }

            if (best == -1) {
                timeline.add("Idle");
                time++;
                continue;
            }

            if (p[best].firstStart == -1) {
                p[best].firstStart = time;
            }
            p[best].remaining--;
            timeline.add("P" + p[best].pid);
            time++;

            if (p[best].remaining == 0) {
                p[best].completion = time;
                finished++;
            }
        }
        return timeline;
    }

    // Input
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        int n = readNumber(input, "Enter number of processes: ", 1, 20);
        Process[] p = new Process[n];

        for (int i = 0; i < n; i++) {
            int at = readNumber(input, "P" + (i + 1) + " Arrival Time: ", 0, 999);
            int bt = readNumber(input, "P" + (i + 1) + " Burst Time: ", 1, 999);
            p[i] = new Process(i + 1, at, bt);
        }

        ArrayList<String> timeline = schedule(p);
        printGantt(timeline);
        printResults(p, timeline.size());
    }

    // Gantt Chart
    static void printGantt(ArrayList<String> timeline) {
        String bars = "|";
        String times = "";

        for (int t = 0; t < timeline.size(); t++) {
            boolean newBlock = (t == 0) || !timeline.get(t).equals(timeline.get(t - 1));
            if (newBlock) {
                String cell = " " + timeline.get(t) + " |";
                bars += cell;
                times += String.format("%-" + cell.length() + "d", t);
            }
        }
        times += timeline.size();

        System.out.println("\nGantt Chart:");
        System.out.println(bars);
        System.out.println(times);
    }

    // Results
    static void printResults(Process[] p, int totalTime) {
        double totalTAT = 0, totalWT = 0, totalRT = 0;
        int busyTime = 0;

        System.out.println("\nPID\tAT\tBT\tCT\tTAT\tWT\tRT");
        for (Process x : p) {
            int tat = x.completion - x.arrival;
            int wt  = tat - x.burst;
            int rt  = x.firstStart - x.arrival;

            System.out.println("P" + x.pid + "\t" + x.arrival + "\t" + x.burst + "\t"
                    + x.completion + "\t" + tat + "\t" + wt + "\t" + rt);

            totalTAT += tat;
            totalWT += wt;
            totalRT += rt;
            busyTime += x.burst;
        }

        int n = p.length;
        System.out.printf("%nAverage Turnaround Time: %.2f%n", totalTAT / n);
        System.out.printf("Average Waiting Time: %.2f%n", totalWT / n);
        System.out.printf("Average Response Time: %.2f%n", totalRT / n);
        System.out.printf("CPU Utilization: %.2f%% (%d / %d)%n", 100.0 * busyTime / totalTime, busyTime, totalTime);
        System.out.printf("Throughput: %.4f processes per unit (%d / %d)%n", (double) n / totalTime, n, totalTime);
    }

    // Input Validation
    static int readNumber(Scanner input, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (input.hasNextInt()) {
                int value = input.nextInt();
                if (value >= min && value <= max) return value;
                System.out.println("Please enter a number from " + min + " to " + max + ".");
            } else {
                System.out.println("Invalid input. Please enter a whole number.");
                input.next();
            }
        }
    }
}
