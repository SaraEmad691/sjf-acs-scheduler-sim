# Adaptive Container Scheduler

A Java CPU-scheduling simulator for a node running mixed containerized workloads: CPU-heavy batch jobs (e.g. model training) alongside latency-sensitive interactive jobs (e.g. a live web server).

It simulates two schedulers side by side, **Preemptive Shortest-Job First (SJF)** and a custom multi-tier **Adaptive Container Scheduler (ACS)**, charges context-switch overhead on every preemption, and reports per-process and average performance metrics so the two can be compared.

## Table of Contents

- [Features](#features)
- [Schedulers](#schedulers)
  - [Preemptive SJF](#1-preemptive-shortest-job-first-sjf)
  - [Adaptive Container Scheduler (ACS)](#2-adaptive-container-scheduler-acs)
  - [SJF vs. ACS at a glance](#sjf-vs-acs-at-a-glance)
- [Metrics](#metrics)
- [Getting Started](#getting-started)
- [Worked Example](#worked-example)
- [Analysis Report](#analysis-report)

## Features

- Preemptive SJF with context-switch accounting
- Three-part ACS: Round Robin entry tier, non-preemptive priority tier, and aging
- Millisecond-accurate execution timeline (running, context switching, idle)
- Per-time-step tier/queue state output for ACS
- Waiting, turnaround, and response time per process, plus averages
- Configurable context-switch cost (`CS`) and Round Robin quantum (`Q`)
- Original task data is never modified, so several schedulers can run on the same input
- Optional GUI

## Schedulers

### 1. Preemptive Shortest-Job First (SJF)

Also known as Shortest Remaining Time First (SRTF). At every time unit, the process with the **shortest remaining burst time** among all arrived, unfinished processes holds the CPU.

**Rules**

1. A process becomes eligible when its arrival time is reached.
2. When a new process arrives, or the running one finishes, the scheduler picks the eligible process with the smallest remaining time.
3. If a newly arrived process has a strictly shorter remaining time than the running one, the running process is preempted.
4. Every switch from one process to a different one costs `CS` time units, during which no process makes progress.
5. If no process is eligible, the CPU idles until the next arrival.
6. Ties are broken by earlier arrival time, then by process name. This keeps results deterministic.

**Trade-offs**

- Minimizes average waiting time among the common scheduling algorithms, since short jobs never queue behind long ones.
- Long jobs can starve if short jobs keep arriving.
- Frequent preemptions make the cost of `CS` more visible as it grows.

### 2. Adaptive Container Scheduler (ACS)

A multi-tier scheduler that treats short interactive jobs and long batch jobs differently, without needing to know burst times in advance.

**Tier 1: Round Robin (initial state)**
Every new process starts in a Round Robin queue with a fixed quantum `Q`. This gives interactive jobs quick first access to the CPU and keeps response time low.

**Tier 2: Demotion to non-preemptive priority**
If a process uses its entire quantum without finishing, it is flagged as a CPU-bound batch job and moved to the Tier 2 priority queue (lower number means higher priority). Tier 1 always runs before Tier 2. Once a Tier 2 process starts running, it cannot be preempted until it completes.

**Tier 3: Aging**
To prevent starvation of low-priority processes, the priority of each process waiting in Tier 2 improves as it waits. In the provided test cases, the effective priority improves by 1 for every 4 time units waited:

```
effective priority = initial priority - floor(waiting time / 4)
```

**Context switching** is charged whenever the CPU moves from one process to a different one.

### SJF vs. ACS at a glance

| | Preemptive SJF | ACS |
|---|---|---|
| Needs burst times in advance | Yes (remaining time) | No |
| Preemptive | Yes, on every arrival | Tier 1 only; Tier 2 is non-preemptive |
| Selection criterion | Shortest remaining time | Round Robin, then priority with aging |
| Starvation protection | None | Aging in Tier 2 |
| Strength | Lowest average waiting time | Fast response for short jobs, no starvation |
| Weakness | Starves long jobs; many context switches | Quantum choice matters; demoted jobs run to completion |

## Metrics

For each process:

| Metric | Formula |
|---|---|
| Turnaround time | finish time - arrival time |
| Waiting time | turnaround time - burst time |
| Response time | first time on CPU - arrival time |

Across all processes: **average waiting time** and **average turnaround time**.

## Getting Started

### Prerequisites

- JDK 17 or later

### Build and run

```bash
git clone https://github.com/<your-username>/adaptive-container-scheduler.git
cd adaptive-container-scheduler
javac *.java
java Main
```

### Input format

```
<Q> <CS>
<number of processes>
<name> <arrival time> <burst time> <initial priority>
...
```

Example:

```
3 0
3
P1 0 4 2
P2 1 7 3
P3 3 2 1
```

## Worked Example

Processes (`Q = 3`, `CS = 0`):

| Process | Arrival | Burst | Priority |
|---------|---------|-------|----------|
| P1 | 0 | 4 | 2 |
| P2 | 1 | 7 | 3 |
| P3 | 3 | 2 | 1 |

**Preemptive SJF**

| Process | Finish | Turnaround | Waiting |
|---------|--------|------------|---------|
| P1 | 4 | 4 | 0 |
| P2 | 13 | 12 | 5 |
| P3 | 6 | 3 | 1 |

Average turnaround: 6.33, average waiting: 2.00.

**ACS**

| Process | Finish | Turnaround | Waiting |
|---------|--------|------------|---------|
| P1 | 9 | 9 | 5 |
| P2 | 13 | 12 | 5 |
| P3 | 8 | 5 | 3 |

Average turnaround: 8.67, average waiting: 4.33.

Here SJF wins on averages because P1 needs only one more unit when P3 arrives, so it finishes without interruption. ACS demotes P1 and P2 after one full quantum, and P3 is served first in Tier 1, which favors short late arrivals over earlier batch jobs.

### ACS step-by-step output

For each time step the simulator prints the running process and the state of both tiers:

```
Time  Process  Tiers
0     P1       Tier 1: [P1 (remaining: 4, Priority: 2)]
3     P2       Tier 1: [P2 (remaining: 7, Priority: 3), P3 (remaining: 2, Priority: 1)]
               Tier 2: [P1 (remaining: 1, Priority: 2)]
6     P3       Tier 1: [P3 (remaining: 2, Priority: 1)]
               Tier 2: [P1 (remaining: 1, Priority: 2), P2 (remaining: 4, Priority: 3)]
```

## Analysis Report

The accompanying PDF report covers:

- How different `CS` and `Q` values affect average waiting and turnaround time, with graphs for each test case
- The trade-offs of ACS Tier 2 demotion: CPU utilization versus response time

## Course Context

Developed for CS241: Operating Systems 1, Faculty of Computers and Artificial Intelligence, Cairo University.
