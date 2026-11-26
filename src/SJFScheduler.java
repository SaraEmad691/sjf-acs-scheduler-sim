import java.util.ArrayList;
import java.util.Comparator;

public class SJFScheduler implements Scheduler{
    @Override
    public SchedulerResult start(Task[] tasks, int CS, int Q){

        Runner runner = new Runner(CS,tasks);
        ArrayList<Task> arrived = new ArrayList<>();

        while(!runner.allFinished()){
            ArrayList<Task> newArrival= runner.getArrived();
            for(Task task : newArrival){
                arrived.add(task);
            }
            arrived.sort(Comparator.comparingInt(Task::getRemainingTime));
            if(!arrived.isEmpty()){
                Task shortestJob = arrived.get(0);
                runner.run(shortestJob);
                if(shortestJob.isFinished()) arrived.remove(0);
            }else{
                runner.idle();
            }

        }
        return runner.getResults();
    }
    public void outputSimulation(Task[] tasks, int CS, int Q){
        SchedulerResult schedulerResult = start(tasks, CS, Q);
        System.out.println("\nTime  Process");
        for(TimeSegment segment : schedulerResult.getSegments()){
            if(segment.getStatus() == Status.RUNNING_TASK){
                System.out.println(segment);
            }else if(segment.getStatus() == Status.IDLE){
                System.out.printf("%-2d-%-2d%5s\n",segment.getStartTime(),segment.getEndTime(),"Idle");
            }else{
                System.out.printf("%-2d-%-2d%5s\n",segment.getStartTime(),segment.getEndTime(),"CS");
            }
        }

        System.out.println("\nProcess  ArrivalTime  FinishTime  TurnaroundTime  WaitingTime  ResponseTime");
        for(Task task : schedulerResult.getTasks()){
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

