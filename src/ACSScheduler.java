
import java.util.Queue;
import java.util.TreeMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Collections;

public class ACSScheduler implements Scheduler {

        private static class Snapshot {
        final int time;
        final String tier1, tier2;
        final List<String> agingNotes;

        Snapshot(int time, String tier1, String tier2, List<String> agingNotes) {
            this.time = time;
            this.tier1 = tier1;
            this.tier2 = tier2;
            this.agingNotes = agingNotes;
        }
    }

    private final ArrayList<Snapshot> snapshots = new ArrayList<>();
    private List<String> lastAgingNotes = new ArrayList<>();

    private static String format(Collection<Task> q) {
        if (q.isEmpty()) return "[Empty]";
        StringBuilder sb = new StringBuilder("[");
        boolean first = true;
        for (Task t : q) {
            if (!first) sb.append(", ");
            sb.append(t);
            first = false;
        }
        return sb.append("]").toString();
    }

    private void snapshot(int time, Queue<Task> t1, ArrayList<Task> t2, List<String> notes) {
        for (Task t : t2) t.age(time);   
        snapshots.add(new Snapshot(time, format(t1), format(t2), notes));
    }

    private static int latestArrival(ArrayList<Task> arrived) {
        int m = 0;
        for (Task t : arrived) m = Math.max(m, t.getArrivalTime());
        return m;
    }   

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
        snapshots.clear();

        while (!runner.allFinished()) {

            newArrivals = runner.getArrived();

            tier1Queue.addAll(newArrivals);

            if (tier1Queue.isEmpty()) {

                if (tier2Queue.isEmpty()) {
                    // No tasks available in either tier
                    runner.idle();
                } else {
                        Task next = pickFromTier2(tier2Queue, runner.getCurrentTime());
                        snapshot(runner.getCurrentTime(), tier1Queue, tier2Queue, lastAgingNotes);
                        tier2Queue.remove(next);

                        // Non-preemptive: once started, runs until finished
                        while (!next.isFinished()) {
                            runner.run(next);
                            ArrayList<Task> arr = runner.getArrived();
                            tier1Queue.addAll(arr); // arrivals queue up in Tier 1 but cannot preempt
                            if (!arr.isEmpty()) {   // NEW
                                snapshot(latestArrival(arr), tier1Queue, tier2Queue, new ArrayList<>());
                            }
                        }

                }

            } else {

                snapshot(runner.getCurrentTime(), tier1Queue, tier2Queue, new ArrayList<>());   // NEW
                Task currentTask = tier1Queue.poll();

                for (int i = 1; i <= Q; i++) {

                    runner.run(currentTask);

                    // Collect processes that arrived during execution
                    newArrivals = runner.getArrived();
                    tier1Queue.addAll(newArrivals);

                    if (!newArrivals.isEmpty()) {   // NEW
                        snapshot(latestArrival(newArrivals), tier1Queue, tier2Queue, new ArrayList<>());
                    }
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

        snapshot(runner.getCurrentTime(), tier1Queue, tier2Queue, new ArrayList<>());   // NEW: الحالة النهائية
        return runner.getResults();
    }

    private static final Comparator<Task> TIER2_ORDER =
            Comparator.comparingInt(Task::getEffectivePriority)   // lower number = higher priority
                    .thenComparingInt(t -> t.enterTier2Time)    // tie: waited longer goes first
                    .thenComparing(Task::getName);              // tie: deterministic

    private Task pickFromTier2(ArrayList<Task> tier2, int now) {
        lastAgingNotes = applyAging(tier2, now);                 // Tier 3 hook (Person 4 owns this)
        return Collections.min(tier2, TIER2_ORDER);
    }

    
    private List<String> applyAging(ArrayList<Task> tier2, int now) {
        List<String> notes = new ArrayList<>();
        for (Task t : tier2) {
            t.age(now);
            notes.add(t.agingNote(now));
        }
        return notes;
    }

    private String processAt(SchedulerResult r, int t) {
        for (TimeSegment seg : r.getSegments()) {
            if (t >= seg.getStartTime() && t < seg.getEndTime()) {
                if (seg.getStatus() == Status.RUNNING_TASK) return seg.getTask().getName();
                if (seg.getStatus() == Status.IDLE) return "Idle";
                return "CS";
            }
        }
        return "";
    }

    public void printDemotionMatrix(SchedulerResult result) {
        // If two snapshots share a time (e.g. an arrival and a decision), the last one wins
        TreeMap<Integer, Snapshot> byTime = new TreeMap<>();
        for (Snapshot s : snapshots) byTime.put(s.time, s);

        int end = 0;
        for (TimeSegment seg : result.getSegments()) end = Math.max(end, seg.getEndTime());

        String indent = " ".repeat(15);
        System.out.println("\nDemotion Matrix");
        System.out.println("Time  Process  Tier");

        for (int t = 0; t <= end; t++) {
            Snapshot s = byTime.get(t);
            if (t == end && s == null) break;

            if (s != null) {
                for (String note : s.agingNotes) System.out.println("      " + note);
            }

            System.out.printf("%-6d%-9s", t, t < end ? processAt(result, t) : "");

            if (s != null) {
                System.out.println("Tier 1: " + s.tier1);
                System.out.println(indent + "Tier 2: " + s.tier2);
            } else {
                System.out.println();
            }
        }
    }
    public void outputSimulation(Task[] tasks, int CS, int Q) {
        SchedulerResult schedulerResult = start(tasks, CS, Q);

        printDemotionMatrix(schedulerResult);
        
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
