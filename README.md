# Operating System Simulation Project

## CS4448 - Operating System Concepts

### Project Overview

This project implements a comprehensive simulation of basic Operating System kernel operations including:
- Process scheduling and dispatching
- State transitions (7-state process model with suspended states)
- Priority scheduling combined with Round Robin
- Multi-threaded execution
- Context switching and preemption

---

## Project Requirements Implemented

### ✅ 1. Kernel Process Simulation
- **Dispatching**: Implemented via `Dispatcher` class with context switching
- **Scheduling**: Hybrid Priority + Round Robin algorithm via `Scheduler` class
- **State Transitions**: Full 7-state model with suspended states

### ✅ 2. Scheduling Algorithms
- **Priority Scheduling**: Processes with higher priority execute first
- **Round Robin**: Processes with same priority share CPU using time quantum (4 time units)
- **Preemption**: Automatic preemption when time quantum expires
- **Starvation Prevention**: Aging mechanism increases priority of waiting processes

### ✅ 3. Process State Management
All 11 state transitions properly implemented:
- NEW → READY (admission)
- READY → RUNNING (dispatch)
- RUNNING → READY (preemption)
- RUNNING → BLOCKED (I/O wait - infrastructure ready)
- BLOCKED → READY (I/O complete)
- RUNNING → TERMINATED (completion)
- READY → SUSPENDED_READY (swap out ready process)
- SUSPENDED_READY → READY (swap in ready process)
- BLOCKED → SUSPENDED_BLOCKED (swap out blocked process)
- SUSPENDED_BLOCKED → SUSPENDED_READY (I/O complete while suspended)
- SUSPENDED_BLOCKED → BLOCKED (swap in blocked process)

### ✅ 4. Multi-Threading (Two Concurrent Threads)
**Thread 1 - ProcessGenerator**:
- Creates processes with random priorities and burst times
- Transitions processes from NEW to READY
- Adds processes to shared ready queue
- Runs concurrently with Thread 2

**Thread 2 - CPUScheduler**:
- Executes processes using Priority + Round Robin
- Manages context switches via Dispatcher
- Handles preemption and completion
- Updates statistics and metrics

**Synchronization Features**:
- Shared ready queue with synchronized access
- Thread communication via wait/notify
- Race condition prevention using locks
- Demonstrates true concurrent execution

### ✅ 5. Solaris Process Execution Description
Comprehensive explanation in [`SOLARIS_DESCRIPTION.md`](SOLARIS_DESCRIPTION.md) covering:
- Four-level threading architecture (Process → ULT → LWP → Kernel Thread)
- Multicore execution and SMP
- Scheduler activations and thread mapping
- Interrupt handling as threads
- Detailed execution flow examples

### ✅ 6. High-Level Programming Language
- **Language**: Java
- **Version**: Java 8+
- **Paradigm**: Object-Oriented Programming

### ✅ 7. Class Diagram
Detailed UML class diagram provided in [`CLASS_DIAGRAM.md`](CLASS_DIAGRAM.md) showing:
- All classes and their relationships
- Methods and attributes
- Data flow between components
- Thread synchronization points

---

## Project Structure

```
os-sim/
├── src/
│   ├── ProcessState.java          # Enum for 5-state process model
│   ├── ProcessControlBlock.java   # PCB data structure
│   ├── Scheduler.java              # Priority + Round Robin scheduler
│   ├── Dispatcher.java             # Context switching and dispatch
│   ├── ProcessGenerator.java      # Thread 1: Process creation
│   ├── CPUScheduler.java          # Thread 2: Process execution
│   ├── Statistics.java             # Performance metrics
│   └── OSSimulator.java           # Main controller
├── CLASS_DIAGRAM.md               # UML class diagram
├── SOLARIS_DESCRIPTION.md         # Detailed Solaris explanation
└── README.md                      # This file
```

---

## How to Compile and Run

### Prerequisites
- Java Development Kit (JDK) 8 or higher
- Terminal/Command Prompt
- Unix-like system (macOS/Linux) for shell scripts (optional)

### Quick Start (Using Scripts - Recommended)

```bash
# Make scripts executable (first time only)
chmod +x compile.sh run.sh

# Compile the project
./compile.sh

# Run the simulation
./run.sh

# Or just run (auto-compiles if needed)
./run.sh
```

### Manual Compilation

```bash
# Compile all Java files into bin directory
javac -d bin -sourcepath src src/*.java

# Run the simulation
cd bin && java OSSimulator
```

### Project Structure

```
os-sim/
├── README.md              # This file
├── compile.sh             # Compilation script
├── run.sh                 # Run script
├── docs/                  # Documentation
│   ├── CLASS_DIAGRAM.md
│   ├── PROJECT_SUMMARY.md
│   ├── PROJECT_STRUCTURE.md
│   ├── QUICK_START.md
│   ├── SOLARIS_DESCRIPTION.md
│   └── STATE_TRANSITIONS.md
├── src/                   # Source code
│   ├── ProcessState.java
│   ├── ProcessControlBlock.java
│   ├── Statistics.java
│   ├── Scheduler.java
│   ├── Dispatcher.java
│   ├── CPUScheduler.java
│   ├── ProcessGenerator.java
│   └── OSSimulator.java
└── bin/                   # Compiled classes (generated)
```

---

## Simulation Parameters

| Parameter | Value | Description |
|-----------|-------|-------------|
| **Time Quantum** | 4 time units | Round Robin time slice |
| **Total Processes** | 10 | Number of processes generated |
| **Priority Range** | 1-10 | 10 = Highest priority |
| **Burst Time Range** | 3-12 time units | CPU time required |
| **Aging Threshold** | 5 time units | Priority increase interval |
| **Context Switch Time** | 1 time unit | Overhead per switch |

---

## Expected Output

The simulation produces:

1. **Process Generation Log** (Thread 1)
   - Shows each process being created and admitted

2. **CPU Execution Log** (Thread 2)
   - Dispatch events
   - Execution progress
   - Preemption and completion events

3. **Process Details Table**
   - PID, Priority, Burst Time
   - Arrival, Completion times
   - Waiting and Turnaround times

4. **Performance Statistics**
   - Average Waiting Time
   - Average Turnaround Time
   - Average Response Time
   - CPU Utilization
   - Throughput
   - Context Switches

5. **Thread Execution Summary**
   - Thread 1 and Thread 2 activities
   - Concurrency features demonstrated
   - State transitions performed

---

## Key Classes Explained

### ProcessControlBlock (PCB)
The core data structure representing a process. Contains:
- Process identification (PID)
- Current state (NEW, READY, RUNNING, BLOCKED, TERMINATED)
- Priority level
- CPU burst time and remaining time
- Timing information (arrival, completion, waiting, turnaround)
- Methods for state transitions

### Scheduler
Implements hybrid scheduling algorithm:
- Selects highest priority process first
- Uses Round Robin for processes with same priority
- Applies aging to prevent starvation
- Determines when to preempt processes

### Dispatcher
Handles low-level execution:
- Context switching between processes
- State transitions (READY → RUNNING)
- Process execution
- Preemption handling

### ProcessGenerator (Thread 1)
Producer thread that:
- Generates processes with random attributes
- Adds processes to ready queue
- Demonstrates thread synchronization

### CPUScheduler (Thread 2)
Consumer thread that:
- Selects and executes processes
- Manages context switches
- Updates statistics
- Demonstrates concurrent execution

---

## Performance Metrics

The simulation calculates:

1. **Average Waiting Time**: Time processes spend in READY queue
2. **Average Turnaround Time**: Completion time - Arrival time
3. **Average Response Time**: First execution - Arrival time
4. **CPU Utilization**: Percentage of time CPU is busy
5. **Throughput**: Processes completed per time unit
6. **Context Switches**: Number of process switches

---

## Multi-Threading Demonstration

The project demonstrates **true concurrent execution**:

- **Thread 1** and **Thread 2** run simultaneously
- **Shared data structures** protected by synchronization
- **Producer-Consumer pattern** with ready queue as buffer
- **wait/notify** mechanism for thread communication
- **Race condition prevention** via synchronized blocks

### Thread Interaction Example:
```
[T1 - Time   0] Generated: P1[State=Ready, Priority=7, Burst=8]
[T2 - Time   1] Dispatched: P1 (Priority=7, Remaining=8)
  [Time   2] P1 executing... (Remaining: 7)
[T1 - Time   2] Generated: P2[State=Ready, Priority=9, Burst=5]
  [Time   3] P1 executing... (Remaining: 6)
  [Time   4] P1 executing... (Remaining: 5)
  [Time   5] P1 executing... (Remaining: 4)
  [Time   6] P1 PREEMPTED (Quantum expired)
[T2 - Time   6] Dispatched: P2 (Priority=9, Remaining=5)
```

---

## Academic Integrity

This is an original implementation created for CS4448. All code, documentation, and analysis are original work. No plagiarism from external sources or other students.

---

## Author

CS4448 Operating System Simulation Project  
January 2026

---

## License

This project is submitted as coursework for CS4448. All rights reserved.
