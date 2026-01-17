# Process State Transition Diagram

## Seven-State Process Model

```
┌─────────────────────────────────────────────────────────────────────────┐
│                     PROCESS STATE TRANSITIONS                           │
└─────────────────────────────────────────────────────────────────────────┘


                                   ┌──────────┐
                                   │   NEW    │
                                   │  (Born)  │
                                   └────┬─────┘
                                        │
                                   (1) admit()
                                        │
                                        ↓
                      ┌─────────────────────────────────┐
                      │          READY                  │
                      │   (Waiting for CPU)             │
                      │   [In Ready Queue]              │
                      └──┬────────┬─────────────────┬───┘
                         │        │                 ↑
                   (2) dispatch() │            (3) preempt()
                    [Scheduler]   │           [Quantum expired]
                         │    (7) suspendReady()    │
                         │        │                 │
                         │        ↓                 │
                         │   ┌──────────────────┐  │
                         │   │ SUSPENDED_READY  │  │
                         │   │  (Swapped Out)   │  │
                         │   └──────────────────┘  │
                         │        │                 │
                         │   (8) activateReady()   │
                         │        │                 │
                         │        └─────────────────┘
                         ↓
                      ┌──────────────────────────────┐
                      │         RUNNING              │
                      │   (Executing on CPU)         │
                      └──┬──────────────┬────────────┘
                         │              │
                         │              │
                 (4) block()     (6) terminate()
              [Wait for I/O]    [Process complete]
                         │              │
                         ↓              ↓
                    ┌─────────┐    ┌──────────┐
                    │ BLOCKED │    │TERMINATED│
                    │(Waiting)│    │  (Dead)  │
                    └────┬──┬─┘    └──────────┘
                         │  │
                  (5) unblock()  (9) suspendBlocked()
                   [I/O complete]     │
                         │            ↓
                         │       ┌──────────────────┐
                         │       │SUSPENDED_BLOCKED│
                         │       │ (Swapped + I/O) │
                         │       └──┬───────────┬───┘
                         │          │           │
                         │    (10) unblockSuspended()  (11) activateBlocked()
                         │          │           │
                         │          ↓           └──────┐
                         │     [To SUSPENDED_READY]    │
                         │                             ↓
                         └──────────────┐         [To BLOCKED]
                                        │
                                        ↓
                                   [To READY]
```

## Transition Details

### (1) NEW → READY: Admission
- **Triggered by**: Process Generator (Thread 1)
- **Method**: `PCB.admit()`
- **Action**: Process enters ready queue
- **Code**:
  ```java
  newProcess.admit();
  readyQueue.add(newProcess);
  ```

### (2) READY → RUNNING: Dispatch
- **Triggered by**: CPU Scheduler (Thread 2)
- **Method**: `PCB.dispatch(currentTime)`
- **Action**: 
  - Scheduler selects highest priority process
  - Dispatcher performs context switch
  - Process begins execution
- **Code**:
  ```java
  ProcessControlBlock selected = scheduler.selectNextProcess(readyQueue);
  dispatcher.contextSwitch(selected, currentTime);
  ```

### (3) RUNNING → READY: Preemption
- **Triggered by**: Time quantum expiration
- **Method**: `PCB.preempt()`
- **Reason**: Round Robin time quantum (4 units) expired
- **Action**: 
  - Save process state
  - Return to back of ready queue
  - Reset quantum counter
- **Code**:
  ```java
  if (scheduler.shouldPreempt(currentProcess)) {
      ProcessControlBlock preempted = dispatcher.preemptCurrentProcess();
      readyQueue.add(preempted);
  }
  ```

### (4) RUNNING → BLOCKED: I/O Wait
- **Triggered by**: Process requests I/O
- **Method**: `PCB.block()`
- **Action**: Move to blocked queue (infrastructure ready, not in demo)
- **Code**:
  ```java
  currentProcess.block();
  blockedQueue.add(currentProcess);
  ```

### (5) BLOCKED → READY: I/O Completion
- **Triggered by**: I/O operation completes
- **Method**: `PCB.unblock()`
- **Action**: Return to ready queue
- **Code**:
  ```java
  completedProcess.unblock();
  readyQueue.add(completedProcess);
  ```

### (6) RUNNING → TERMINATED: Completion
- **Triggered by**: Process finishes execution (remaining time = 0)
- **Method**: `PCB.terminate(currentTime)`
- **Action**: 
  - Record completion time
  - Calculate turnaround time
  - Update statistics
- **Code**:
  ```java
  boolean isComplete = dispatcher.executeCurrentProcess();
  if (isComplete) {
      dispatcher.terminateCurrentProcess(currentTime);
      statistics.recordCompletedProcess(process);
  }
  ```

### (7) READY → SUSPENDED_READY: Suspend from Ready
- **Triggered by**: Memory shortage, system needs to swap out processes
- **Method**: `PCB.suspendReady()`
- **Action**: Process is moved from main memory to disk, remains ready to run
- **Code**:
  ```java
  process.suspendReady();
  suspendedReadyQueue.add(process);
  ```

### (8) SUSPENDED_READY → READY: Activate to Ready
- **Triggered by**: Memory becomes available, process swapped back in
- **Method**: `PCB.activateReady()`
- **Action**: Process is loaded back into main memory
- **Code**:
  ```java
  process.activateReady();
  readyQueue.add(process);
  ```

### (9) BLOCKED → SUSPENDED_BLOCKED: Suspend while Blocked
- **Triggered by**: Memory shortage while process is blocked
- **Method**: `PCB.suspendBlocked()`
- **Action**: Blocked process is swapped to disk to free memory
- **Code**:
  ```java
  process.suspendBlocked();
  suspendedBlockedQueue.add(process);
  ```

### (10) SUSPENDED_BLOCKED → SUSPENDED_READY: I/O Complete while Suspended
- **Triggered by**: I/O completes for a suspended process
- **Method**: `PCB.unblockSuspended()`
- **Action**: Process is ready to run but still on disk
- **Code**:
  ```java
  process.unblockSuspended();
  suspendedReadyQueue.add(process);
  ```

### (11) SUSPENDED_BLOCKED → BLOCKED: Activate to Blocked
- **Triggered by**: Need to bring blocked process back to memory
- **Method**: `PCB.activateBlocked()`
- **Action**: Process is loaded back into memory while still waiting for I/O
- **Code**:
  ```java
  process.activateBlocked();
  blockedQueue.add(process);
  ```

---

## Scheduling Flow Diagram

```
┌────────────────────────────────────────────────────────────────────┐
│                    THREAD 1: Process Generator                     │
└────────────────────────────────────────────────────────────────────┘
                              │
                    ┌─────────┴─────────┐
                    │  Generate Process │
                    │  (Random PID,     │
                    │   Priority, Burst)│
                    └─────────┬─────────┘
                              │
                    ┌─────────┴─────────┐
                    │   State = NEW     │
                    └─────────┬─────────┘
                              │
                    ┌─────────┴─────────┐
                    │  admit() → READY  │
                    └─────────┬─────────┘
                              │
                              ↓
              ┌───────────────────────────────┐
              │     Shared Ready Queue        │
              │  [Synchronized Access]        │
              │                               │
              │  P5[Priority=6, Burst=9]      │
              │  P3[Priority=6, Burst=6]      │
              │  P2[Priority=9, Burst=12] ←── │
              │  P1[Priority=10, Burst=7] ←── │  [FIFO within priority]
              └───────────────┬───────────────┘
                              │
                              ↓
┌────────────────────────────────────────────────────────────────────┐
│                    THREAD 2: CPU Scheduler                         │
└────────────────────────────────────────────────────────────────────┘
                              │
              ┌───────────────┴───────────────┐
              │   Scheduler.selectNextProcess │
              │   (Priority + Round Robin)    │
              └───────────────┬───────────────┘
                              │
                   Select Highest Priority
                              │
              ┌───────────────┴───────────────┐
              │ If tie: Select first (FIFO)   │
              └───────────────┬───────────────┘
                              │
                              ↓
                    ┌─────────────────┐
                    │  P1 Selected    │
                    │  (Priority=10)  │
                    └────────┬────────┘
                             │
              ┌──────────────┴──────────────┐
              │  Dispatcher.contextSwitch() │
              │  (READY → RUNNING)          │
              └──────────────┬──────────────┘
                             │
                             ↓
              ┌──────────────────────────────┐
              │     Execute for Quantum      │
              │     (4 time units max)       │
              └──────────────┬───────────────┘
                             │
                   ┌─────────┴─────────┐
                   │                   │
              Complete?              Quantum
                  Yes               Expired?
                   │                   │
                   ↓                   ↓
          ┌────────────────┐    ┌─────────────┐
          │   TERMINATED   │    │   PREEMPT   │
          │  (Statistics)  │    │  → READY    │
          └────────────────┘    └──────┬──────┘
                                       │
                                       ↓
                              Back to Ready Queue
                              (End of queue)
```

---

## Priority + Round Robin Algorithm

### Selection Logic

```
FOR each scheduling decision:
    1. Find highest priority in ready queue
    2. Among processes with same priority:
       - Select first in queue (FIFO)
    3. Remove selected process from queue
    4. Dispatch to CPU

DURING execution:
    FOR each time unit:
        - Execute process
        - Increment time used
        - IF remaining time == 0:
            TERMINATE process
        - ELSE IF time quantum expired:
            PREEMPT process
            ADD to back of ready queue
```

### Example Scenario

**Ready Queue State**:
```
Position  Process  Priority  Remaining
   1        P6        10         4
   2        P2         9        12
   3        P4         9         8
   4        P3         6         6
   5        P5         6         9
```

**Selection**: P6 (highest priority)

After P6 completes:
```
Position  Process  Priority  Remaining
   1        P2         9        12
   2        P4         9         8     ← Both priority 9
   3        P3         6         6
   4        P5         6         9
```

**Selection**: P2 (priority 9, first in queue)

After P2 uses quantum (4 units), preempted:
```
Position  Process  Priority  Remaining
   1        P4         9         8
   2        P3         6         6
   3        P5         6         9
   4        P2         9         8     ← Moved to back
```

**Selection**: P4 (priority 9, now first)

---

## Context Switch Overhead

```
┌──────────────────────────────────────────────────┐
│         Context Switch Components                │
├──────────────────────────────────────────────────┤
│                                                  │
│  1. Save State of Old Process                   │
│     - Program counter                           │
│     - Registers                                 │
│     - Stack pointer                             │
│     - Process state → READY                     │
│                                                  │
│  2. Update Process Control Blocks               │
│     - Time quantum used                         │
│     - Waiting time                              │
│     - Statistics                                │
│                                                  │
│  3. Load State of New Process                   │
│     - Restore program counter                   │
│     - Restore registers                         │
│     - Process state → RUNNING                   │
│                                                  │
│  4. Overhead Time: 1 time unit                  │
│                                                  │
└──────────────────────────────────────────────────┘
```

---

## Aging Mechanism (Starvation Prevention)

```
EVERY time unit in ready queue:
    FOR each process in ready queue:
        process.incrementWaitingTime()
        
        IF waiting_time % aging_threshold == 0:
            process.age()  // Increase priority
            IF priority < 10:
                priority++
```

**Example**:
- Process P7: Priority 4, waiting 5 time units
- Aging threshold: 5
- Action: Priority 4 → 5
- Effect: Better chance of selection

This prevents low-priority processes from waiting indefinitely.

---

## Multi-Threading Synchronization

```
THREAD 1 (Producer)                SHARED DATA              THREAD 2 (Consumer)
      │                                 │                           │
      │  synchronized(lock) {           │                           │
      │    create process               │                           │
      │    readyQueue.add(process) ─────┼──→ Queue                  │
      │    lock.notifyAll()             │    [P1, P2, P3]           │
      │  }                              │                           │
      │                                 │         ↓                 │
      │                                 │                           │
      │                                 │    synchronized(lock) {   │
      │                                 │      if (queue.empty)     │
      │                                 │        lock.wait()        │
      │                                 │      process = queue.remove()
      │                                 │      execute(process)     │
      │                                 │    }                      │
      │                                 │                           │
```

**Synchronization Points**:
1. **Adding to ready queue** (Thread 1)
2. **Removing from ready queue** (Thread 2)
3. **Updating statistics** (Both threads)
4. **Checking process states** (Thread 2)

---

## Timeline Example

```
Time  Thread 1           Ready Queue        Thread 2           Running Process
────  ─────────────────  ─────────────────  ─────────────────  ───────────────
 0    Generate P1        [P1]               Idle               -
 1    -                  [P1]               Dispatch P1        P1 (Pri=10)
 2    Generate P2        [P2]               Execute P1         P1
 3    -                  [P2]               Execute P1         P1
 4    Generate P3        [P2,P3]            Execute P1         P1
 5    -                  [P2,P3]            Execute P1         P1
 6    -                  [P2,P3,P1]         Preempt P1         -
 7    -                  [P3,P1]            Dispatch P2        P2 (Pri=9)
 8    -                  [P3,P1]            Execute P2         P2
...
```

This visualization shows how both threads work simultaneously with synchronized access to shared data structures.
