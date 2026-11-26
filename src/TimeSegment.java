public class TimeSegment {
    private final int startTime;
    private final int endTime;
    private final Status status;
    private final Task task;
    private int remainingTime = 0;

    private TimeSegment(int startTime, int endTime,Status status, Task task, int remainingTime){
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.task = task;
        this.remainingTime = remainingTime;
    }
    public static TimeSegment create(int startTime, int endTime,Status status, Task task,int remainingTime){
        if(endTime <= startTime) throw new IllegalArgumentException("endTime:"+ endTime +" must be greater than startTime:"+startTime);
        return new TimeSegment(startTime, endTime,status, task,remainingTime);
    }

    public int getSegmentLength(){
        return endTime - startTime;
    }

    public int getStartTime(){
        return startTime;
    }
    public int getEndTime(){
        return endTime;
    }
    public Status getStatus(){
        return status;
    }
    public Task getTask(){
        return task;
    }

    public void setRemainingTime(int remainingTime){
        this.remainingTime = remainingTime ;
    }

    public int getRemainingTime() {
        return remainingTime;
    }

    @Override
    public String toString(){
        return String.format("%d-%d  %s (remaining: %d)",startTime, endTime, task.getName(), remainingTime);
    }
}
