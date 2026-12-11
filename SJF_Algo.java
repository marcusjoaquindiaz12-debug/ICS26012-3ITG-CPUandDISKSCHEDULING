package SJF;

import java.util.ArrayList;
import java.util.Scanner;

//Shortest Job First (SJF)
//Owner: Daniel Lewis V. Holganza

public class SJF_Algo {

    // Each process is one row: [0] PID, [1] AT, [2] BT, [3] CT, [4] TAT, [5] WT, [6] RT

    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        int numberOfProcesses = readNumber(input, "Enter number of process: ", 1, 20);
        int[][] processes = new int[numberOfProcesses][7];

        System.out.println("Enter Arrival Time:");
        for (int i = 0; i < numberOfProcesses; i++) {
            processes[i][0] = i + 1;
            processes[i][1] = readNumber(input, "P" + (i + 1) + ": ", 0, 999);
        }

        System.out.println("Enter Burst Time:");
        for (int i = 0; i < numberOfProcesses; i++) {
            processes[i][2] = readNumber(input, "P" + (i + 1) + ": ", 1, 999);
        }

        boolean[] isFinished = new boolean[numberOfProcesses];
        int currentTime = 0;
        int finishedCount = 0;

        while (finishedCount < numberOfProcesses) {
            int shortestJob = -1;
            for (int i = 0; i < numberOfProcesses; i++) {
                if (isFinished[i] || processes[i][1] > currentTime) {
                    continue;
                }
                if (shortestJob == -1
                        || processes[i][2] < processes[shortestJob][2]
                        || (processes[i][2] == processes[shortestJob][2]
                            && processes[i][1] < processes[shortestJob][1])) {
                    shortestJob = i;
                }
            }

            if (shortestJob == -1) {
                currentTime++;
                continue;
            }

            int startTime = currentTime;
            currentTime += processes[shortestJob][2];
            processes[shortestJob][3] = currentTime;
            processes[shortestJob][4] = processes[shortestJob][3] - processes[shortestJob][1];
            processes[shortestJob][5] = processes[shortestJob][4] - processes[shortestJob][2];
            processes[shortestJob][6] = startTime - processes[shortestJob][1];
            isFinished[shortestJob] = true;
            finishedCount++;
        }

        int total_tat = 0;
        int total_wt = 0;
        int total_rt = 0;
        int busyTime = 0;
        int totalTime = 0;
        System.out.println("P\tAT\tBT\tCT\tTAT\tWT\tRT");
        for (int[] p : processes) {
            System.out.println("P" + p[0] + "\t" + p[1] + "\t" + p[2] + "\t"
                    + p[3] + "\t" + p[4] + "\t" + p[5] + "\t" + p[6]);
            total_tat += p[4];
            total_wt += p[5];
            total_rt += p[6];
            busyTime += p[2];
            totalTime = Math.max(totalTime, p[3]);
        }

        float avg_tat = (float) total_tat / numberOfProcesses;
        float avg_wt = (float) total_wt / numberOfProcesses;
        float avg_rt = (float) total_rt / numberOfProcesses;
        float cpuUtilization = (float) busyTime / totalTime * 100;
        float throughput = (float) numberOfProcesses / totalTime;
        System.out.println("Average Turnaround Time= " + avg_tat);
        System.out.println("Average Waiting Time= " + avg_wt);
        System.out.println("Average Response Time= " + avg_rt);
        System.out.println("CPU Utilization= " + cpuUtilization + "%");
        System.out.println("Throughput= " + throughput);
    }
    // SJF Scheduling: fills in CT, TAT, WT, RT of each process.
    // Returns the timeline (who used the CPU at each time unit) for the Gantt chart.
    public static ArrayList<String> schedule(int[][] processes) {
        int numberOfProcesses = processes.length;
        ArrayList<String> timeline = new ArrayList<>();
        boolean[] isFinished = new boolean[numberOfProcesses];
        int currentTime = 0;
        int finishedCount = 0;

        while (finishedCount < numberOfProcesses) {
            int shortestJob = -1;
            for (int i = 0; i < numberOfProcesses; i++) {
                if (isFinished[i] || processes[i][1] > currentTime) {
                    continue;
                }
                if (shortestJob == -1
                        || processes[i][2] < processes[shortestJob][2]
                        || (processes[i][2] == processes[shortestJob][2]
                            && processes[i][1] < processes[shortestJob][1])) {
                    shortestJob = i;
                }
            }

            if (shortestJob == -1) {
                timeline.add("Idle");
                currentTime++;
                continue;
            }

            int startTime = currentTime;
            for (int t = 0; t < processes[shortestJob][2]; t++) {
                timeline.add("P" + processes[shortestJob][0]);
            }
            currentTime += processes[shortestJob][2];
            processes[shortestJob][3] = currentTime;
            processes[shortestJob][4] = processes[shortestJob][3] - processes[shortestJob][1];
            processes[shortestJob][5] = processes[shortestJob][4] - processes[shortestJob][2];
            processes[shortestJob][6] = startTime - processes[shortestJob][1];
            isFinished[shortestJob] = true;
            finishedCount++;
        }

        return timeline;
    }

    public static int readNumber(Scanner input, String message, int min, int max) {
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
