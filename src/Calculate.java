import java.util.ArrayList;

public class Calculate {
    static public double avgWaiting(ArrayList<Task> tasks){
        if(tasks.size() == 0) return 0;
        int sum = 0;
        for(Task task : tasks){
            sum += task.getWaitingTime();
        }
        return (double) sum/tasks.size();
    }
    static public double avgTurnaround(ArrayList<Task> tasks){
        if(tasks.size() == 0) return 0;
        int sum = 0;
        for(Task task : tasks){
            sum += task.getTurnaroundTime();
        }
        return (double) sum/tasks.size();
    }

}