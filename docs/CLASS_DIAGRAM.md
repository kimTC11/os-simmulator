# Operating System Simulation - Class Diagram

## UML Class Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                          <<enumeration>>                                    │
│                           ProcessState                                      │
├─────────────────────────────────────────────────────────────────────────────┤
│ + NEW                                                                       │
│ + READY                                                                     │
│ + RUNNING                                                                   │
│ + BLOCKED                                                                   │
│ + SUSPENDED_READY                                                           │
│ + SUSPENDED_BLOCKED                                                         │
│ + TERMINATED                                                                │
├─────────────────────────────────────────────────────────────────────────────┤
│ + getDisplayName(): String                                                  │
└─────────────────────────────────────────────────────────────────────────────┘
                                    △
                                    │ uses
                                    │
┌─────────────────────────────────────────────────────────────────────────────┐
│                        ProcessControlBlock                                  │
├─────────────────────────────────────────────────────────────────────────────┤
│ - pid: int                                                                  │
│ - state: ProcessState                                                       │
│ - priority: int                                                             │
│ - burstTime: int                                                            │
│ - remainingTime: int                                                        │
│ - timeQuantumUsed: int                                                      │
│ - arrivalTime: int                                                          │
│ - completionTime: int                                                       │
│ - waitingTime: int                                                          │
│ - turnaroundTime: int                                                       │
│ - responseTime: int                                                         │
│ - firstExecutionTime: int                                                   │
│ - firstExecution: boolean                                                   │
├─────────────────────────────────────────────────────────────────────────────┤
│ + ProcessControlBlock(pid, priority, burst, arrival)                       │
│ + admit(): void                         // NEW -> READY                     │
│ + dispatch(currentTime): void           // READY -> RUNNING                 │
│ + preempt(): void                       // RUNNING -> READY                 │
│ + block(): void                         // RUNNING -> BLOCKED               │
│ + unblock(): void                       // BLOCKED -> READY                 │
│ + terminate(currentTime): void          // RUNNING -> TERMINATED            │
│ + suspendReady(): void                  // READY -> SUSPENDED_READY         │
│ + suspendBlocked(): void                // BLOCKED -> SUSPENDED_BLOCKED     │
│ + activateReady(): void                 // SUSPENDED_READY -> READY         │
│ + activateBlocked(): void               // SUSPENDED_BLOCKED -> BLOCKED     │
│ + unblockSuspended(): void              // SUSPENDED_BLOCKED -> SUSPENDED_READY │
│ + execute(): boolean                                                        │
│ + incrementWaitingTime(): void                                              │
│ + age(): void                                                               │
│ + getPid(): int                                                             │
│ + getState(): ProcessState                                                  │
│ + getPriority(): int                                                        │
│ + getRemainingTime(): int                                                   │
│ + isComplete(): boolean                                                     │
└─────────────────────────────────────────────────────────────────────────────┘
           △                        △                         △
           │ manages                │ schedules               │ executes
           │                        │                         │
┌──────────────────┐    ┌─────────────────────┐    ┌─────────────────────────┐
│   Statistics     │    │     Scheduler       │    │     Dispatcher          │
├──────────────────┤    ├─────────────────────┤    ├─────────────────────────┤
│ - totalProcesses │    │ - timeQuantum: int  │    │ - contextSwitchTime:int │
│ - completed      │    │ - agingThreshold    │    │ - currentProcess: PCB   │
│ - totalWaiting   │    ├─────────────────────┤    ├─────────────────────────┤
│ - totalTurnaround│    │ + selectNextProcess │    │ + contextSwitch()       │
│ - contextSwitches│    │   (queue): PCB      │    │ + executeCurrentProcess │
├──────────────────┤    │ + applyAging(queue) │    │ + terminateCurrentProc  │
│ + increment...() │    │ + shouldPreempt(pcb)│    │ + preemptCurrentProc()  │
│ + recordCompleted│    │   : boolean         │    │ + getCurrentProcess()   │
│ + getAverage...()│    └─────────────────────┘    │ + isIdle(): boolean     │
│ + printStatistics│             △                 └─────────────────────────┘
└──────────────────┘             │ uses                      △
                                 │                           │ uses
                                 │                           │
┌─────────────────────────────────────────────────────────────────────────────┐
│                  <<interface>> Runnable                                     │
└─────────────────────────────────────────────────────────────────────────────┘
                    △                                    △
                    │ implements                         │ implements
                    │                                    │
┌──────────────────────────────────┐    ┌───────────────────────────────────┐
│     ProcessGenerator             │    │        CPUScheduler               │
│     (Thread 1)                   │    │        (Thread 2)                 │
├──────────────────────────────────┤    ├───────────────────────────────────┤
│ - readyQueue: Queue<PCB>         │    │ - readyQueue: Queue<PCB>          │
│ - allProcesses: List<PCB>        │    │ - allProcesses: List<PCB>         │
│ - statistics: Statistics         │    │ - statistics: Statistics          │
│ - queueLock: Object              │    │ - queueLock: Object               │
│ - running: volatile boolean      │    │ - scheduler: Scheduler            │
│ - nextPID: int                   │    │ - dispatcher: Dispatcher          │
│ - currentTime: int               │    │ - currentTime: int                │
│ - totalProcessesToGenerate: int  │    │ - idleTime: int                   │
├──────────────────────────────────┤    ├───────────────────────────────────┤
│ + run(): void                    │    │ + run(): void                     │
│ - generateProcess(): PCB         │    │ - executeProcess(PCB): void       │
│ + stop(): void                   │    │ - updateWaitingTimes(): void      │
│ + isRunning(): boolean           │    │ - allProcessesComplete(): boolean │
└──────────────────────────────────┘    │ + stop(): void                    │
            │                            │ + isRunning(): boolean            │
            │ creates                    └───────────────────────────────────┘
            ↓                                        │ executes
┌──────────────────────────────────────────────────────────────────────────────┐
│                           OSSimulator                                        │
│                          (Main Controller)                                   │
├──────────────────────────────────────────────────────────────────────────────┤
│ - readyQueue: Queue<ProcessControlBlock>                                     │
│ - allProcesses: List<ProcessControlBlock>                                    │
│ - statistics: Statistics                                                     │
│ - queueLock: Object                                                          │
│ - TIME_QUANTUM: static final int = 4                                         │
│ - TOTAL_PROCESSES: static final int = 10                                     │
│ - MAX_EXECUTION_TIME: static final int = 200                                 │
├──────────────────────────────────────────────────────────────────────────────┤
│ + OSSimulator()                                                              │
│ + runSimulation(): void                                                      │
│ - printWelcomeBanner(): void                                                 │
│ - printResults(realTime): void                                               │
│ - printThreadSummary(): void                                                 │
│ + main(args: String[]): void                                                 │
└──────────────────────────────────────────────────────────────────────────────┘
```

## Class Relationships

### Composition/Aggregation
- **OSSimulator** creates and manages:
  - `Queue<ProcessControlBlock>` readyQueue (shared)
  - `List<ProcessControlBlock>` allProcesses (shared)
  - `Statistics` statistics (shared)
  - `Object` queueLock (synchronization)

- **ProcessGenerator** (Thread 1) references:
  - readyQueue (shared)
  - allProcesses (shared)
  - statistics (shared)
  - queueLock (shared)

- **CPUScheduler** (Thread 2) references:
  - readyQueue (shared)
  - allProcesses (shared)
  - statistics (shared)
  - queueLock (shared)
  - Scheduler (composition)
  - Dispatcher (composition)

### Dependencies
- **ProcessControlBlock** depends on `ProcessState` enum
- **Scheduler** operates on `Queue<ProcessControlBlock>`
- **Dispatcher** manages `ProcessControlBlock` state
- **CPUScheduler** uses `Scheduler` and `Dispatcher`
- **ProcessGenerator** creates `ProcessControlBlock` instances

### Inheritance
- **ProcessGenerator** implements `Runnable`
- **CPUScheduler** implements `Runnable`

## Data Flow

```
ProcessGenerator (T1)                     CPUScheduler (T2)
        │                                         │
        ├─> Creates PCB                           │
        │                                         │
        ├─> State: NEW -> READY                   │
        │                                         │
        ├─> Add to readyQueue ────────────────────┤
        │   (synchronized)                        │
        │                                         │
        │                                         ├─> Scheduler.selectNextProcess()
        │                                         │   (Priority + Round Robin)
        │                                         │
        │                                         ├─> Dispatcher.contextSwitch()
        │                                         │   (READY -> RUNNING)
        │                                         │
        │                                         ├─> Execute process
        │                                         │
        │                                         ├─> Check quantum / completion
        │                                         │
        │                                         ├─> Preempt (RUNNING -> READY)
        │                                         │   OR
        │   Back to readyQueue <────────────────  │   Terminate (RUNNING -> TERMINATED)
        │   (if preempted)                        │
```

## Thread Synchronization Points

1. **Shared Ready Queue**: Both threads access `readyQueue`
   - Protected by `synchronized(queueLock)`
   
2. **Thread Communication**:
   - Thread 1 adds processes → `queueLock.notifyAll()`
   - Thread 2 waits for processes → `queueLock.wait()`

3. **Statistics Updates**:
   - All methods in `Statistics` are `synchronized`

## Key Design Patterns

1. **Producer-Consumer Pattern**:
   - ProcessGenerator (Producer) creates processes
   - CPUScheduler (Consumer) executes processes
   - Ready queue acts as buffer

2. **State Pattern**:
   - ProcessState enum with well-defined transitions
   - PCB manages its own state transitions

3. **Strategy Pattern**:
   - Scheduler interface could support multiple algorithms
   - Current implementation: Priority + Round Robin

4. **Monitor Pattern**:
   - Synchronization using shared lock object
   - wait/notify for thread coordination
