public class TimeSegment {
    private final int startTime;
    private final int endTime;
    private final Status status;
    private final Task task;

    private TimeSegment(int startTime, int endTime,Status status, Task task){
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.task = task;
    }
    public static TimeSegment create(int startTime, int endTime,Status status, Task task){
        if(endTime <= startTime) throw new IllegalArgumentException("endTime:"+ endTime +" must be greater than startTime:"+startTime);
        return new TimeSegment(startTime, endTime,status, task);
    }
    public static TimeSegment create(int startTime, int endTime,Status status){
        return create(startTime, endTime, status, null);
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
}
