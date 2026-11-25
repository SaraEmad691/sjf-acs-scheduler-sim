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

    public static final int AGING_INTERVAL = 4;

    public void age(int now) {
        effectivePriority = initialPriority - (now - enterTier2Time) / AGING_INTERVAL;
    }

    public String agingNote(int now) {
        int waited = now - enterTier2Time;
        int aging = waited / AGING_INTERVAL;
        String base = String.format("%s: Waited from T=%d to T=%d (%d units).",
                name, enterTier2Time, now, waited);
        if (aging == 0) return base + " Effective Priority = " + effectivePriority;
        return base + String.format(" Aging: floor(%d/%d) = %d. Effective Priority = %d - %d = %d",
                waited, AGING_INTERVAL, aging, initialPriority, aging, effectivePriority);
    }

    @Override
    public String toString(){
        return String.format("%s (remaining: %d, Priority: %d)",name, remainingTime, effectivePriority);
    }

}