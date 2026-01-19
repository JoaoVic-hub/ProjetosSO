import java.util.*;
import java.io.*;

public class Projeto01 {


    static class Process implements Comparable<Process> {
        int id;
        int arrivalTime;
        int burstTime;
        int remainingTime;
        int startTime;
        int finishTime;
        boolean started;

        public Process(int id, int arrivalTime, int burstTime) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.remainingTime = burstTime;
            this.startTime = -1;
            this.finishTime = 0;
            this.started = false;
        }

        public Process copy() {
            return new Process(this.id, this.arrivalTime, this.burstTime);
        }

        @Override
        public int compareTo(Process other) {
            if (this.arrivalTime != other.arrivalTime) {
                return Integer.compare(this.arrivalTime, other.arrivalTime);
            }
            return Integer.compare(this.id, other.id);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Process> initialProcesses = new ArrayList<>();
        int idCounter = 0;

        while (scanner.hasNext()) {
            if (scanner.hasNextInt()) {
                int arrival = scanner.nextInt();
                int burst = scanner.nextInt();
                initialProcesses.add(new Process(idCounter++, arrival, burst));
            } else {
                scanner.next();
            }
        }
        scanner.close();

        runFCFS(deepCopy(initialProcesses));
        runSJF(deepCopy(initialProcesses));
        runRR(deepCopy(initialProcesses), 2); // Quantum = 2
    }

    private static List<Process> deepCopy(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(p.copy());
        }
        return copy;
    }

    // --- ALGORITMOS ---

    private static void runFCFS(List<Process> processes) {
        Collections.sort(processes);

        int currentTime = 0;

        for (Process p : processes) {
            if (currentTime < p.arrivalTime) {
                currentTime = p.arrivalTime;
            }

            p.startTime = currentTime;
            currentTime += p.burstTime;
            p.finishTime = currentTime;
        }

        printStats("FCFS", processes);
    }

    private static void runSJF(List<Process> processes) {
        Collections.sort(processes);

        PriorityQueue<Process> readyQueue = new PriorityQueue<>((p1, p2) -> {
            if (p1.burstTime != p2.burstTime) return Integer.compare(p1.burstTime, p2.burstTime);
            if (p1.arrivalTime != p2.arrivalTime) return Integer.compare(p1.arrivalTime, p2.arrivalTime);
            return Integer.compare(p1.id, p2.id);
        });

        List<Process> finished = new ArrayList<>();
        int currentTime = 0;
        int completed = 0;
        int n = processes.size();
        int processIndex = 0;

        while (completed < n) {
            while (processIndex < n && processes.get(processIndex).arrivalTime <= currentTime) {
                readyQueue.add(processes.get(processIndex));
                processIndex++;
            }

            if (readyQueue.isEmpty()) {
                if (processIndex < n) {
                    currentTime = processes.get(processIndex).arrivalTime;
                }
            } else {
                Process p = readyQueue.poll();
                p.startTime = currentTime;
                p.finishTime = currentTime + p.burstTime;
                currentTime += p.burstTime;

                finished.add(p);
                completed++;
            }
        }

        printStats("SJF", finished);
    }

    private static void runRR(List<Process> processes, int quantum) {
        Collections.sort(processes);

        Queue<Process> readyQueue = new LinkedList<>();
        int currentTime = 0;
        int processIndex = 0;
        int n = processes.size();
        int completed = 0;

        if (n > 0) {
            if (processes.get(0).arrivalTime > currentTime) {
                currentTime = processes.get(0).arrivalTime;
            }
        }

        while(processIndex < n && processes.get(processIndex).arrivalTime <= currentTime) {
            readyQueue.add(processes.get(processIndex));
            processIndex++;
        }

        while (completed < n) {
            if (readyQueue.isEmpty()) {
                if (processIndex < n) {
                    currentTime = processes.get(processIndex).arrivalTime;
                    while(processIndex < n && processes.get(processIndex).arrivalTime <= currentTime) {
                        readyQueue.add(processes.get(processIndex));
                        processIndex++;
                    }
                }
            } else {
                Process p = readyQueue.poll();

                if (!p.started) {
                    p.startTime = currentTime;
                    p.started = true;
                }

                int timeSlice = Math.min(quantum, p.remainingTime);
                p.remainingTime -= timeSlice;
                currentTime += timeSlice;

                while (processIndex < n && processes.get(processIndex).arrivalTime <= currentTime) {
                    readyQueue.add(processes.get(processIndex));
                    processIndex++;
                }

                if (p.remainingTime > 0) {
                    readyQueue.add(p);
                } else {
                    p.finishTime = currentTime;
                    completed++;
                }
            }
        }

        printStats("RR", processes);
    }

    // --- CALCULO E IMPRESSAO DE METRICAS ---
    private static void printStats(String algorithm, List<Process> processes) {
        double totalTurnaround = 0;
        double totalResponse = 0;
        double totalWait = 0;
        int n = processes.size();

        for (Process p : processes) {
            int turnaround = p.finishTime - p.arrivalTime;
            int response = p.startTime - p.arrivalTime;
            int wait = turnaround - p.burstTime;

            totalTurnaround += turnaround;
            totalResponse += response;
            totalWait += wait;
        }

        double avgTurnaround = totalTurnaround / n;
        double avgResponse = totalResponse / n;
        double avgWait = totalWait / n;

        System.out.printf(java.util.Locale.forLanguageTag("pt-BR"),
                "%s %.1f %.1f %.1f%n",
                algorithm, avgTurnaround, avgResponse, avgWait);
    }
}