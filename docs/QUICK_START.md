# Quick Start Guide

## Running the Simulation

### Step 1: Navigate to Source Directory
```bash
cd /Users/kimcuong/source/cs4448/os-sim/src
```

### Step 2: Compile (if needed)
```bash
javac *.java
```

### Step 3: Run
```bash
java OSSimulator
```

---

## What the Simulation Demonstrates

### 1. Process Control Block (PCB)
- **File**: `ProcessControlBlock.java`
- Each process has:
  - PID (Process ID)
  - State (NEW, READY, RUNNING, BLOCKED, TERMINATED)
  - Priority (1-10)
  - Burst time, remaining time, waiting time
  - Arrival time, completion time, turnaround time

### 2. Process States (5-State Model)
- **File**: `ProcessState.java`
- **NEW**: Process is being created
- **READY**: Waiting in ready queue for CPU
- **RUNNING**: Currently executing on CPU
- **BLOCKED**: Waiting for I/O (infrastructure ready)
- **TERMINATED**: Execution complete

### 3. State Transitions
```
NEW ─(admit)─> READY ─(dispatch)─> RUNNING ─(terminate)─> TERMINATED
                 ^                     │
                 │                     │
                 └──(preempt/quantum)──┘
```

### 4. Scheduling Algorithm
- **File**: `Scheduler.java`
- **Priority Scheduling**: Higher priority processes execute first
- **Round Robin**: Same-priority processes share CPU in time quantum (4 units)
- **Aging**: Low-priority processes get priority boost after waiting

### 5. Dispatcher
- **File**: `Dispatcher.java`
- Performs context switching
- Transitions: READY → RUNNING
- Handles preemption: RUNNING → READY
- Manages termination: RUNNING → TERMINATED

### 6. Two Concurrent Threads

#### Thread 1: Process Generator
- **File**: `ProcessGenerator.java`
- **Purpose**: Creates new processes
- **Actions**:
  - Generate processes with random attributes
  - Transition NEW → READY
  - Add to shared ready queue
  - Notify CPU scheduler

#### Thread 2: CPU Scheduler
- **File**: `CPUScheduler.java`
- **Purpose**: Execute processes
- **Actions**:
  - Select highest priority process
  - Dispatch to CPU
  - Execute for time quantum
  - Preempt or terminate
  - Update statistics

### 7. Thread Synchronization
```java
synchronized (queueLock) {
    // Protected access to shared ready queue
    readyQueue.add(process);
    queueLock.notifyAll(); // Wake up waiting thread
}
```

---

## Understanding the Output

### Process Generation (Thread 1)
```
[T1 - Time   0] Generated: P1[State=Ready, Priority=10, Burst=7]
```
- Thread 1 created Process 1
- Priority 10 (highest)
- Needs 7 time units of CPU

### Process Dispatch (Thread 2)
```
[T2 - Time   2] Dispatched: P1 (Priority=10, Remaining=7)
```
- Thread 2 selected P1 for execution
- Context switch occurred
- State: READY → RUNNING

### Process Execution
```
  [Time   3] P1 executing... (Remaining: 6)
  [Time   4] P1 executing... (Remaining: 5)
```
- P1 executing on CPU
- Remaining time decreasing

### Preemption (Time Quantum Expired)
```
  [Time   6] P1 PREEMPTED (Quantum expired, returned to ready queue)
```
- P1 used 4 time units (quantum limit)
- State: RUNNING → READY
- Returns to back of queue

### Termination
```
  [Time  10] P1 TERMINATED (Turnaround=10, Waiting=2)
```
- P1 completed execution
- State: RUNNING → TERMINATED
- Turnaround time: 10 units
- Waiting time: 2 units

---

## Key Metrics Explained

### Average Waiting Time
- Time processes spend in READY queue
- Lower is better
- Formula: Total waiting time ÷ Number of processes

### Average Turnaround Time
- Time from arrival to completion
- Formula: Completion time - Arrival time
- Includes waiting + execution

### CPU Utilization
- Percentage of time CPU is busy
- Formula: (Total burst time ÷ Total execution time) × 100
- Higher is better (less idle time)

### Throughput
- Processes completed per time unit
- Formula: Completed processes ÷ Total execution time
- Higher is better

### Context Switches
- Number of times CPU switched between processes
- Too many = overhead
- Too few = poor responsiveness

---

## Customization

### Change Simulation Parameters
Edit in `OSSimulator.java`:

```java
private static final int TIME_QUANTUM = 4;        // Round Robin quantum
private static final int TOTAL_PROCESSES = 10;    // Number of processes
private static final int MAX_EXECUTION_TIME = 200; // Max simulation time
```

### Change Process Attributes
Edit in `ProcessGenerator.java`:

```java
private final int minBurstTime = 3;      // Minimum CPU time
private final int maxBurstTime = 12;     // Maximum CPU time
private final int minPriority = 1;       // Lowest priority
private final int maxPriority = 10;      // Highest priority
private final int arrivalInterval = 2;   // Time between arrivals
```

---

## Files Reference

| File | Purpose | Key Features |
|------|---------|--------------|
| `ProcessState.java` | Process states enum | 5-state model |
| `ProcessControlBlock.java` | PCB data structure | All process info |
| `Scheduler.java` | Scheduling logic | Priority + RR |
| `Dispatcher.java` | Context switching | State transitions |
| `ProcessGenerator.java` | Thread 1 | Creates processes |
| `CPUScheduler.java` | Thread 2 | Executes processes |
| `Statistics.java` | Metrics collection | Performance stats |
| `OSSimulator.java` | Main program | Coordinates all |

---

## Common Issues

### "Class not found" error
```bash
# Make sure you're in the src directory
cd src
java OSSimulator
```

### Compilation errors
```bash
# Recompile all files
javac *.java
```

### Want longer simulation?
```java
// In OSSimulator.java, change:
private static final int TOTAL_PROCESSES = 20;  // More processes
```

---

## Project Requirements Checklist

✅ Kernel operations simulation (dispatching, scheduling, transitions)  
✅ Round Robin + Priority scheduling  
✅ Process state changes  
✅ Two concurrent threads  
✅ Thread execution results shown  
✅ Solaris multicore description  
✅ High-level language (Java)  
✅ Class diagram provided  
✅ Original implementation (no plagiarism)

---

## Questions?

Review these files for details:
- `README.md` - Full project documentation
- `CLASS_DIAGRAM.md` - UML diagram and architecture
- `SOLARIS_DESCRIPTION.md` - Detailed Solaris explanation
- Source code comments - Inline documentation
