
import java.util.Queue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.PriorityQueue;

public class ACSScheduler implements Scheduler {

    @Override
    public SchedulerResult start(Task[] tasks, int CS, int Q) {

        if (Q <= 0) {
            throw new IllegalArgumentException("Quantum must be positive");
        }

        // Tier 1: Round Robin
        Queue<Task> tier1Queue = new LinkedList<>();

        // Temporary Tier 2 handoff queue
        PriorityQueue<Task> tier2Queue = new PriorityQueue<>(
                Comparator.comparingInt(Task::getEffectivePriority));

        Runner runner = new Runner(CS, tasks);

        ArrayList<Task> newArrivals;

        while (!runner.allFinished()) {

            newArrivals = runner.getArrived();

            tier1Queue.addAll(newArrivals);

            if (tier1Queue.isEmpty()) {

                if (tier2Queue.isEmpty()) {
                    // No tasks available in either tier
                    runner.idle();
                } else {
                    // Tier 2 execution will be implemented
                    // by Person 3.
                    // SeifEldin part
                    throw new UnsupportedOperationException(
                            "Tier 2 execution is not implemented yet");
                }

            } else {

                Task currentTask = tier1Queue.poll();

                for (int i = 1; i <= Q; i++) {

                    runner.run(currentTask);

                    // Collect processes that arrived during execution
                    newArrivals = runner.getArrived();
                    tier1Queue.addAll(newArrivals);

                    if (currentTask.isFinished()) {
                        break;
                    }
                }

                // Demote unfinished tasks to Tier 2
                if (!currentTask.isFinished()) {

                    currentTask.tier = Tier.TIER2;
                    currentTask.enterTier2Time = runner.getCurrentTime();

                    tier2Queue.add(currentTask);
                }
            }
        }

        return runner.getResults();
    }

    public void outputSimulation(Task[] tasks, int CS, int Q) {
        SchedulerResult schedulerResult = start(tasks, CS, Q);

        System.out.println("\nTime  Process");
        for (TimeSegment segment : schedulerResult.getSegments()) {
            if (segment.getStatus() == Status.RUNNING_TASK) {
                System.out.printf("%-2d-%-2d%5s\n",
                        segment.getStartTime(),
                        segment.getEndTime(),
                        segment.getTask().getName());

            } else if (segment.getStatus() == Status.IDLE) {
                System.out.printf("%-2d-%-2d%5s\n",
                        segment.getStartTime(),
                        segment.getEndTime(), "Idle");

            } else {
                System.out.printf("%-2d-%-2d%5s\n",
                        segment.getStartTime(),
                        segment.getEndTime(), "CS");
            }
        }

        System.out.println("\nProcess  ArrivalTime  FinishTime  TurnaroundTime  WaitingTime  ResponseTime");

        for (Task task : schedulerResult.getTasks()) {
            System.out.printf("%-8s%6d%13d%15d%14d%14d\n",
                    task.getName(),
                    task.getArrivalTime(),
                    task.finishTime,
                    task.getTurnaroundTime(),
                    task.getWaitingTime(),
                    task.getResponseTime());
        }

        System.out.printf("\nAverage Turnaround Time = %.2f time units\n",
                Calculate.avgTurnaround(schedulerResult.getTasks()));

        System.out.printf("Average Waiting Time = %.2f time units\n",
                Calculate.avgWaiting(schedulerResult.getTasks()));
    }

}
