import java.util.ArrayList;
public class SchedulerResult {
    private final ArrayList<Task> tasks = new ArrayList<>();
    private final ArrayList<TimeSegment> segments = new ArrayList<>();

    public SchedulerResult(ArrayList<Task> tasks, ArrayList<TimeSegment> segments){
        for(TimeSegment seg:segments){
            this.segments.add(seg);
        }
        for(Task task : tasks){
            this.tasks.add(task);
        }

    }

    public ArrayList<Task> getTasks(){
        return tasks;
    }

    public ArrayList<TimeSegment> getSegments() {
        return segments;
    }
}
