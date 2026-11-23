public class Task {
    private final String name;
    private final int arrivalTime;
    private final int burstTime;
    private final int initialPriority;
    public int remainingTime;
    public int effectivePriority;
    public Tier tier = Tier.TIER1;
    public int enterTier2Time = -1;
    public int firstEnterTime = -1;
    public int finishTime = -1;

    public Task(String n, int arr, int b, int p){
        name = n;
        arrivalTime = arr;
        burstTime = b;
        remainingTime = burstTime;
        initialPriority = p;
        effectivePriority = p;
    }

    public Task(Task other){
        this(other.name, other.arrivalTime, other.burstTime, other.initialPriority);
    }

    public String getName(){
        return name;
    }
    public int getArrivalTime(){
        return arrivalTime;
    }
    public int getBurstTime(){
        return burstTime;
    }
    public int getEffectivePriority(){
        return effectivePriority;
    }
    public int getInitialPriority(){
        return initialPriority;
    }
    public int getRemainingTime(){return remainingTime;}

    public boolean isFinished(){
        return remainingTime <= 0;
    }

    public int getTurnaroundTime(){
        if(finishTime == -1) return -1;
        return finishTime - arrivalTime;
    }
    public int getWaitingTime(){
        int turnaround = this.getTurnaroundTime();
        if(turnaround == -1) return -1;
        return turnaround - burstTime;
    }
    public int getResponseTime(){
        if(firstEnterTime == -1) return -1;
        return firstEnterTime - arrivalTime;
    }

    @Override
    public String toString(){
        return String.format("%s (remaining: %d, Priority: %d)",name, remainingTime, effectivePriority);
    }

}