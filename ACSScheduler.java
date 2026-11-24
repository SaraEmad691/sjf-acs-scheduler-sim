
import java.util.Queue;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.Collections;

public class ACSScheduler implements Scheduler {

    @Override
    public SchedulerResult start(Task[] tasks, int CS, int Q) {

        if (Q <= 0) {
            throw new IllegalArgumentException("Quantum must be positive");
        }

        // Tier 1: Round Robin
        Queue<Task> tier1Queue = new LinkedList<>();

        
        ArrayList<Task> tier2Queue = new ArrayList<>();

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
                        Task next = pickFromTier2(tier2Queue, runner.getCurrentTime());
                        tier2Queue.remove(next);

                        // Non-preemptive: once started, runs until finished
                        while (!next.isFinished()) {
                            runner.run(next);
                            tier1Queue.addAll(runner.getArrived()); // arrivals queue up in Tier 1 but cannot preempt
                        }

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

    private static final Comparator<Task> TIER2_ORDER =
            Comparator.comparingInt(Task::getEffectivePriority)   // lower number = higher priority
                    .thenComparingInt(t -> t.enterTier2Time)    // tie: waited longer goes first
                    .thenComparing(Task::getName);              // tie: deterministic

    private Task pickFromTier2(ArrayList<Task> tier2, int now) {
        applyAging(tier2, now);                 // Tier 3 hook (Person 4 owns this)
        return Collections.min(tier2, TIER2_ORDER);
    }

    // Person 4 will own and refine this. Stub with the formula from the PDF so you can test.
    private void applyAging(ArrayList<Task> tier2, int now) {
        for (Task t : tier2) {
            int waited = now - t.enterTier2Time;
            t.effectivePriority = t.getInitialPriority() - waited / 4;   // always recompute from initial
        }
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
