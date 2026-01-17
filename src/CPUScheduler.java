import java.util.*;

/**
 * CPUScheduler.java
 * 
 * THREAD 2: CPU Execution/Scheduling Module
 * 
 * Simulates the CPU executing processes from the ready queue.
 * Uses the Scheduler to select processes based on Priority + Round Robin,
 * and the Dispatcher to perform context switches.
 * 
 * This thread runs concurrently with the Process Generator thread,
 * demonstrating multi-threaded OS simulation.
 * 
 * Responsibilities:
 * - Select next process from ready queue using Priority + Round Robin
 * - Execute process for time quantum or until completion
 * - Handle preemption and context switching
 * - Update process states and waiting times
 */
public class CPUScheduler implements Runnable {
    private final Queue<ProcessControlBlock> readyQueue;
    private final List<ProcessControlBlock> allProcesses;
    private final Statistics statistics;
    private final Object queueLock;
    private volatile boolean running;
    
    private final Scheduler scheduler;
    private final Dispatcher dispatcher;
    
    private int currentTime;
    private int idleTime;
    private final int maxExecutionTime; // Maximum time to run before stopping
    
    public CPUScheduler(Queue<ProcessControlBlock> readyQueue,
                       List<ProcessControlBlock> allProcesses,
                       Statistics statistics,
                       Object queueLock,
                       int timeQuantum,
                       int maxExecutionTime) {
        this.readyQueue = readyQueue;
        this.allProcesses = allProcesses;
        this.statistics = statistics;
        this.queueLock = queueLock;
        this.scheduler = new Scheduler(timeQuantum);
        this.dispatcher = new Dispatcher();
        this.running = true;
        this.currentTime = 0;
        this.idleTime = 0;
        this.maxExecutionTime = maxExecutionTime;
    }
    
    @Override
    public void run() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("THREAD 2: CPU Scheduler Started");
        System.out.println("=".repeat(80));
        System.out.printf("Time Quantum: %d time units\n", scheduler.getTimeQuantum());
        System.out.printf("Scheduling Policy: Priority + Round Robin\n\n");
        
        try {
            while (running && currentTime < maxExecutionTime) {
                ProcessControlBlock currentProcess = null;
                
                synchronized (queueLock) {
                    // Update waiting times for all processes in ready queue
                    updateWaitingTimes();
                    
                    // Apply aging to prevent starvation
                    scheduler.applyAging(readyQueue);
                    
                    // Select next process based on Priority + Round Robin
                    currentProcess = scheduler.selectNextProcess(readyQueue);
                    
                    // If no process available, wait for new processes
                    if (currentProcess == null) {
                        // Check if all processes are complete
                        if (allProcessesComplete()) {
                            System.out.println("\n[T2] All processes completed. Shutting down CPU.");
                            break;
                        }
                        
                        // CPU is idle - wait for new processes
                        idleTime++;
                        System.out.printf("[T2 - Time %3d] CPU Idle - Waiting for processes...\n", 
                            currentTime);
                        currentTime++;
                        
                        // Wait for notification from process generator
                        queueLock.wait(200);
                        continue;
                    }
                    
                    // Context switch to new process
                    currentTime = dispatcher.contextSwitch(currentProcess, currentTime);
                    statistics.incrementContextSwitches();
                }
                
                // Log dispatch
                System.out.printf("[T2 - Time %3d] Dispatched: P%d (Priority=%d, Remaining=%d)\n",
                    currentTime, currentProcess.getPid(), currentProcess.getPriority(), 
                    currentProcess.getRemainingTime());
                
                // Execute process
                executeProcess(currentProcess);
                
                // Small delay to visualize execution
                Thread.sleep(150);
            }
            
            System.out.println("\n" + "-".repeat(80));
            System.out.println("THREAD 2: CPU Scheduler Completed");
            System.out.printf("Total execution time: %d time units\n", currentTime);
            System.out.printf("CPU idle time: %d time units\n", idleTime);
            System.out.println("-".repeat(80) + "\n");
            
        } catch (InterruptedException e) {
            System.out.println("CPU Scheduler interrupted.");
            Thread.currentThread().interrupt();
        }
        
        // Record total execution time
        statistics.setTotalExecutionTime(currentTime);
    }
    
    /**
     * Execute the current process until:
     * 1. Time quantum expires (preempt)
     * 2. Process completes (terminate)
     */
    private void executeProcess(ProcessControlBlock process) {
        boolean processComplete = false;
        
        // Execute for time quantum or until completion
        while (process.getTimeQuantumUsed() < scheduler.getTimeQuantum() && !processComplete) {
            // Execute one time unit
            processComplete = dispatcher.executeCurrentProcess();
            currentTime++;
            
            System.out.printf("  [Time %3d] P%d executing... (Remaining: %d)\n",
                currentTime, process.getPid(), process.getRemainingTime());
            
            if (processComplete) {
                // Process completed
                synchronized (queueLock) {
                    dispatcher.terminateCurrentProcess(currentTime);
                    statistics.recordCompletedProcess(process);
                }
                System.out.printf("  [Time %3d] P%d TERMINATED (Turnaround=%d, Waiting=%d)\n\n",
                    currentTime, process.getPid(), process.getTurnaroundTime(), 
                    process.getWaitingTime());
                break;
            }
        }
        
        // If process not complete, preempt it
        if (!processComplete && scheduler.shouldPreempt(process)) {
            synchronized (queueLock) {
                ProcessControlBlock preempted = dispatcher.preemptCurrentProcess();
                if (preempted != null) {
                    readyQueue.add(preempted);
                    System.out.printf("  [Time %3d] P%d PREEMPTED (Quantum expired, returned to ready queue)\n\n",
                        currentTime, preempted.getPid());
                }
            }
        }
    }
    
    /**
     * Update waiting times for all processes in ready queue
     */
    private void updateWaitingTimes() {
        for (ProcessControlBlock pcb : readyQueue) {
            pcb.incrementWaitingTime();
        }
    }
    
    /**
     * Check if all processes are complete
     */
    private boolean allProcessesComplete() {
        synchronized (queueLock) {
            for (ProcessControlBlock pcb : allProcesses) {
                ProcessState state = pcb.getState();
                if (state != ProcessState.TERMINATED && 
                    state != ProcessState.SUSPENDED_READY && 
                    state != ProcessState.SUSPENDED_BLOCKED) {
                    return false;
                }
            }
            return !allProcesses.isEmpty();
        }
    }
    
    /**
     * Stop the CPU scheduler
     */
    public void stop() {
        running = false;
    }
    
    /**
     * Check if scheduler is still running
     */
    public boolean isRunning() {
        return running;
    }
}
