/**
 * ProcessControlBlock.java
 * 
 * Represents the Process Control Block (PCB) - a data structure that contains
 * all information about a process that the OS needs to manage it.
 * 
 * Key Components:
 * - Process Identifier (PID)
 * - Process State
 * - Priority Level
 * - CPU Scheduling Information (burst time, remaining time)
 * - Timing Information (arrival time, completion time, waiting time)
 */
public class ProcessControlBlock {
    // Process Identification
    private final int pid;
    
    // Process State
    private ProcessState state;
    
    // Priority (Higher number = Higher priority)
    private int priority;
    
    // CPU Scheduling Information
    private final int burstTime;        // Total CPU time required
    private int remainingTime;          // Time left to complete
    private int timeQuantumUsed;        // Time used in current quantum
    
    // Timing Information
    private final int arrivalTime;      // When process arrived
    private int completionTime;         // When process finished
    private int waitingTime;            // Total time spent waiting
    private int turnaroundTime;         // Completion - Arrival
    private int responseTime;           // First execution - Arrival
    private int firstExecutionTime;     // When first executed
    
    // Execution tracking
    private boolean firstExecution;     // Has been executed at least once
    
    /**
     * Constructor for creating a new PCB
     * @param pid Process ID
     * @param priority Priority level (1-10, higher = more important)
     * @param burstTime Total CPU time needed
     * @param arrivalTime When process enters the system
     */
    public ProcessControlBlock(int pid, int priority, int burstTime, int arrivalTime) {
        this.pid = pid;
        this.priority = priority;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.arrivalTime = arrivalTime;
        this.state = ProcessState.NEW;
        this.timeQuantumUsed = 0;
        this.firstExecution = false;
        this.waitingTime = 0;
        this.firstExecutionTime = -1;
    }
    
    // State Transition Methods
    
    /**
     * Transition from NEW to READY (Admission to ready queue)
     */
    public void admit() {
        if (state == ProcessState.NEW) {
            state = ProcessState.READY;
        }
    }
    
    /**
     * Transition from READY to RUNNING (Dispatch)
     */
    public void dispatch(int currentTime) {
        if (state == ProcessState.READY) {
            state = ProcessState.RUNNING;
            if (!firstExecution) {
                firstExecution = true;
                firstExecutionTime = currentTime;
                responseTime = currentTime - arrivalTime;
            }
        }
    }
    
    /**
     * Transition from RUNNING to READY (Preemption)
     */
    public void preempt() {
        if (state == ProcessState.RUNNING) {
            state = ProcessState.READY;
            timeQuantumUsed = 0; // Reset quantum counter
        }
    }
    
    /**
     * Transition from RUNNING to BLOCKED (I/O Wait)
     */
    public void block() {
        if (state == ProcessState.RUNNING) {
            state = ProcessState.BLOCKED;
        }
    }
    
    /**
     * Transition from BLOCKED to READY (I/O Complete)
     */
    public void unblock() {
        if (state == ProcessState.BLOCKED) {
            state = ProcessState.READY;
        }
    }
    
    /**
     * Transition from READY to SUSPENDED_READY (Swapped out to disk)
     */
    public void suspendReady() {
        if (state == ProcessState.READY) {
            state = ProcessState.SUSPENDED_READY;
        }
    }
    
    /**
     * Transition from BLOCKED to SUSPENDED_BLOCKED (Swapped out while blocked)
     */
    public void suspendBlocked() {
        if (state == ProcessState.BLOCKED) {
            state = ProcessState.SUSPENDED_BLOCKED;
        }
    }
    
    /**
     * Transition from SUSPENDED_READY to READY (Swapped back in)
     */
    public void activateReady() {
        if (state == ProcessState.SUSPENDED_READY) {
            state = ProcessState.READY;
        }
    }
    
    /**
     * Transition from SUSPENDED_BLOCKED to BLOCKED (Swapped back in)
     */
    public void activateBlocked() {
        if (state == ProcessState.SUSPENDED_BLOCKED) {
            state = ProcessState.BLOCKED;
        }
    }
    
    /**
     * Transition from SUSPENDED_BLOCKED to SUSPENDED_READY (I/O Complete while suspended)
     */
    public void unblockSuspended() {
        if (state == ProcessState.SUSPENDED_BLOCKED) {
            state = ProcessState.SUSPENDED_READY;
        }
    }
    
    /**
     * Transition from RUNNING to TERMINATED (Process Complete)
     */
    public void terminate(int currentTime) {
        if (state == ProcessState.RUNNING) {
            state = ProcessState.TERMINATED;
            completionTime = currentTime;
            turnaroundTime = completionTime - arrivalTime;
        }
    }
    
    /**
     * Execute the process for one time unit
     * @return true if process is complete, false otherwise
     */
    public boolean execute() {
        if (state == ProcessState.RUNNING && remainingTime > 0) {
            remainingTime--;
            timeQuantumUsed++;
            return remainingTime == 0;
        }
        return false;
    }
    
    /**
     * Increment waiting time (called each time unit when in READY or SUSPENDED_READY state)
     */
    public void incrementWaitingTime() {
        if (state == ProcessState.READY || state == ProcessState.SUSPENDED_READY) {
            waitingTime++;
        }
    }
    
    /**
     * Age the process by increasing priority (prevent starvation)
     */
    public void age() {
        if (priority < 10) {
            priority++;
        }
    }
    
    // Getters and Setters
    
    public int getPid() {
        return pid;
    }
    
    public ProcessState getState() {
        return state;
    }
    
    public int getPriority() {
        return priority;
    }
    
    public void setPriority(int priority) {
        this.priority = priority;
    }
    
    public int getBurstTime() {
        return burstTime;
    }
    
    public int getRemainingTime() {
        return remainingTime;
    }
    
    public int getTimeQuantumUsed() {
        return timeQuantumUsed;
    }
    
    public int getArrivalTime() {
        return arrivalTime;
    }
    
    public int getCompletionTime() {
        return completionTime;
    }
    
    public int getWaitingTime() {
        return waitingTime;
    }
    
    public int getTurnaroundTime() {
        return turnaroundTime;
    }
    
    public int getResponseTime() {
        return responseTime;
    }
    
    public boolean isComplete() {
        return remainingTime == 0;
    }
    
    @Override
    public String toString() {
        return String.format("P%d[State=%s, Priority=%d, Burst=%d, Remaining=%d]",
                pid, state, priority, burstTime, remainingTime);
    }
    
    /**
     * Get detailed information about the process
     */
    public String getDetailedInfo() {
        return String.format(
            "Process ID: %d\n" +
            "  State: %s\n" +
            "  Priority: %d\n" +
            "  Burst Time: %d\n" +
            "  Remaining Time: %d\n" +
            "  Arrival Time: %d\n" +
            "  Waiting Time: %d\n" +
            "  Turnaround Time: %d\n" +
            "  Response Time: %d",
            pid, state, priority, burstTime, remainingTime, 
            arrivalTime, waitingTime, turnaroundTime, responseTime
        );
    }
}
