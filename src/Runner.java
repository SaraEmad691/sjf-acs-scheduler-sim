import java.util.ArrayList;
import java.util.Comparator;
public class Runner {

    private int currentTime = 0;
    private final ArrayList<Task> arrivalOrderedTasks = new ArrayList<>();
    private Task lastRunTask = null;
    private int nextArrivalIndex =0;
    private final ArrayList<TimeSegment> timeLine = new ArrayList<>();
    private final int CS;


    public Runner(int CS, Task[] tasks){
        this.CS = CS;
        for(Task task: tasks){
            arrivalOrderedTasks.add(new Task(task));//Doesn't corrupt the original tasks so it can be used by other runners
        }
        arrivalOrderedTasks.sort(Comparator.comparingInt(Task::getArrivalTime));
    }

    public int getCurrentTime(){
        return currentTime;
    }

    public ArrayList<Task> getArrived(){

        ArrayList<Task> arrived = new ArrayList<>();
        Task task;
        if(nextArrivalIndex <arrivalOrderedTasks.size())
            task = arrivalOrderedTasks.get(nextArrivalIndex);
        else
            return arrived;
        int arrivalTime=task.getArrivalTime();

        while(arrivalTime <= currentTime){
            arrived.add(task);
            nextArrivalIndex++;
            if(nextArrivalIndex <arrivalOrderedTasks.size())
                task = arrivalOrderedTasks.get(nextArrivalIndex);
            else
                return arrived;
            arrivalTime=task.getArrivalTime();
        }

        return arrived;
    }

    private void addToTimeLine(int startTime, int endTime, Status status, Task task, int remainingTime){
        timeLine.add(TimeSegment.create(startTime, endTime ,status,task,remainingTime));
    }

    private boolean tryMerge(Task task, Status status, int remainingTime){
        TimeSegment lastSegment = timeLine.get(timeLine.size()-1);
        if(lastSegment.getEndTime() == currentTime &&
                lastSegment.getStatus() == status &&
                lastSegment.getTask() == task)
        {
            timeLine.remove(timeLine.size()-1);
            addToTimeLine(lastSegment.getStartTime(), currentTime+1,status,task,remainingTime);
            return true;
        }
        return false;
    }

    public void run(Task task){
        if(task.remainingTime > 0){
            if(lastRunTask!=null && lastRunTask != task) contextSwitch();
            task.remainingTime -= 1;
            if(task.remainingTime == 0) task.finishTime = currentTime+1;
            if(task.firstEnterTime == -1) task.firstEnterTime = currentTime;
            if(timeLine.isEmpty() || !tryMerge(task,Status.RUNNING_TASK,task.remainingTime)){
                addToTimeLine(currentTime, currentTime+1,Status.RUNNING_TASK,task,task.remainingTime);
            }

            currentTime++;
            lastRunTask = task;
        }else{
            throw new IllegalArgumentException("The task is already finished?!");
        }
    }

    private void contextSwitch(){
        if(CS > 0 ){
            addToTimeLine(currentTime, currentTime+CS,Status.CONTEXT_SWITCH,null,0);
            currentTime += CS;
            lastRunTask = null;
        }
    }

    public void idle(){
        if(timeLine.isEmpty() || !tryMerge(null, Status.IDLE,0)){
            addToTimeLine(currentTime, currentTime+1,Status.IDLE,null,0);
        }
        currentTime++;
        lastRunTask = null;
    }

    public boolean allFinished(){
        if(arrivalOrderedTasks.isEmpty()) return true;
        for(Task task : arrivalOrderedTasks){
            if(!task.isFinished()) return false;
        }
        return true;
    }

    public SchedulerResult getResults(){
        return new SchedulerResult(arrivalOrderedTasks, timeLine);
    }

}
