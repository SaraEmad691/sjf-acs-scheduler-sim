# Cloud-Cluster CPU Scheduling

Java 17 simulator for Cairo University's CS241 Assignment 2. The simulator compares preemptive shortest-job-first (SJF) with the Adaptive Container Scheduler (ACS) on workloads that mix batch and interactive tasks.

## Build and run

PowerShell:

```powershell
New-Item -ItemType Directory -Force build | Out-Null
javac --release 17 -d build (Get-ChildItem src/*.java).FullName
java -cp build Main
```

Bash:

```bash
mkdir -p build
javac --release 17 -d build src/*.java
java -cp build Main
```

Enter the scheduler choice (`1` for SJF or `2` for ACS), context-switch cost, and number of processes. For each process, enter arrival and CPU burst. ACS also reads initial priority for each process and reads the quantum after the last process. The simulator assigns names `P1`, `P2`, and so on. Use nonnegative arrival and switch times, positive bursts and quantum, and integer priorities. Whitespace separates all values.

Assignment example 2 (ACS, CS = 1, Q = 3):

```text
2
1
3
0 5 4
1 6 2
4 4 3
3
```

Expected ACS averages are **11.00 waiting** and **16.00 turnaround**. The finish times for P1, P2, and P3 are 18, 15, and 20.

## Scheduling and output

- **SJF** selects the ready process with the shortest remaining burst.
- **ACS Tier 1** serves arrivals in FIFO order and grants each task up to one round-robin quantum. A task that needs more CPU time moves to Tier 2.
- **ACS Tier 2** dispatches the highest-priority waiting task when Tier 1 is empty. That task runs to completion. Smaller priority numbers rank higher. Every four units of Tier 2 waiting reduce the effective priority by one. Earlier demotion and process name break ties.
- Both schedulers show the execution timeline, per-process waiting, turnaround, and response, and average waiting and turnaround. ACS also shows a row for each tick, with queue snapshots at scheduling decisions and arrivals. The process column shows the running task, `CS`, or `Idle`.

A context switch adds time when the CPU changes directly from one process to another. Initial dispatch and dispatch after an idle interval incur no switch charge.

## Analysis report

The [scheduling analysis PDF](report/scheduling-analysis.pdf) includes graphs of how context-switch cost and quantum affect waiting and turnaround, and a discussion of Tier 2 demotion.

## Optional GUI

After building, run `java -cp build SchedulerGUI`. Select SJF or ACS, enter CS and Q, and enter one process per line as arrival, burst, and priority. SJF ignores priority and Q. Click **Run** to see the timeline and metrics.
