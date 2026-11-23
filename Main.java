import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("1-Shortest Job First Scheduler\n2-Adaptive Container Scheduler");

        Scanner scanner = new Scanner(System.in);
        int choice = scanner.nextInt();

        System.out.println("Enter Context Switch Time");
        int CS = scanner.nextInt();

        if (choice == 1) {
            System.out.println("1-Enter number of processes:");
            int num = scanner.nextInt();
            Task[] tasks = new Task[num];

            for (int i = 1; i <= num; i++) {
                System.out.printf("Enter P%d arrival time: ", i);
                int arrivalTime = scanner.nextInt();

                System.out.printf("Enter P%d burst time: ", i);
                int burstTime = scanner.nextInt();

                tasks[i - 1] = new Task("P" + i, arrivalTime, burstTime, -1);
            }

            SJFScheduler sjfScheduler = new SJFScheduler();
            sjfScheduler.outputSimulation(tasks, CS, -1);
        }

        else if (choice == 2) {
            System.out.println("Enter number of processes:");
            int num = scanner.nextInt();
            Task[] tasks = new Task[num];

            for (int i = 1; i <= num; i++) {
                System.out.printf("Enter P%d arrival time: ", i);
                int arrivalTime = scanner.nextInt();

                System.out.printf("Enter P%d burst time: ", i);
                int burstTime = scanner.nextInt();

                System.out.printf("Enter P%d priority: ", i);
                int priority = scanner.nextInt();

                tasks[i - 1] = new Task("P" + i, arrivalTime, burstTime, priority);
            }

            System.out.println("Enter Round Robin Quantum:");
            int Q = scanner.nextInt();

            ACSScheduler acsScheduler = new ACSScheduler();
            acsScheduler.outputSimulation(tasks, CS, Q);
        }

        scanner.close();
    }
}
