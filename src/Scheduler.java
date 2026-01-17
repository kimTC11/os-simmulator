import java.util.*;

/**
 * Scheduler.java
 * 
 * Implements hybrid scheduling algorithm combining Priority Scheduling and Round Robin:
 * 1. Processes are selected based on HIGHEST PRIORITY first
 * 2. If multiple processes have the same priority, use ROUND ROBIN with time quantum
 * 3. Implements aging to prevent starvation of low-priority processes
 * 
 * Scheduling Criteria:
 * - CPU Utilization: Keep CPU as busy as possible
 * - Throughput: Number of processes completed per time unit
 * - Turnaround Time: Time from submission to completion
 * - Waiting Time: Time spent in ready queue
 * - Response Time: Time from submission to first execution
 */
public class Scheduler {
    private final int timeQuantum;
    private final int agingThreshold;  // Time units before aging occurs
    
    public Scheduler(int timeQuantum) {
        this.timeQuantum = timeQuantum;
        this.agingThreshold = 5; // Age process after 5 time units in ready queue
    }
    
    /**
     * Select the next process to run based on Priority + Round Robin
     * 
     * Algorithm:
     * 1. Find all processes with highest priority
     * 2. If multiple processes with same priority, select the one at front (FIFO/Round Robin)
     * 
     * @param readyQueue The queue of ready processes
     * @return The selected process, or null if queue is empty
     */
    public synchronized ProcessControlBlock selectNextProcess(Queue<ProcessControlBlock> readyQueue) {
        if (readyQueue.isEmpty()) {
            return null;
        }
        
        // Find the highest priority value in the queue
        int highestPriority = readyQueue.stream()
            .mapToInt(ProcessControlBlock::getPriority)
            .max()
            .orElse(0);
        
        // Find the first process with the highest priority (Round Robin among same priority)
        ProcessControlBlock selectedProcess = null;
        for (ProcessControlBlock pcb : readyQueue) {
            if (pcb.getPriority() == highestPriority) {
                selectedProcess = pcb;
                break;
            }
        }
        
        if (selectedProcess != null) {
            readyQueue.remove(selectedProcess);
        }
        
        return selectedProcess;
    }
    
    /**
     * Apply aging to processes in ready queue to prevent starvation
     * Increase priority of processes that have been waiting too long
     * 
     * @param readyQueue The queue of ready processes
     */
    public synchronized void applyAging(Queue<ProcessControlBlock> readyQueue) {
        for (ProcessControlBlock pcb : readyQueue) {
            // If process has been waiting for aging threshold, increase its priority
            if (pcb.getWaitingTime() > 0 && pcb.getWaitingTime() % agingThreshold == 0) {
                pcb.age();
            }
        }
    }
    
    /**
     * Check if the current process should be preempted due to time quantum expiration
     * 
     * @param currentProcess The currently running process
     * @return true if process should be preempted, false otherwise
     */
    public boolean shouldPreempt(ProcessControlBlock currentProcess) {
        if (currentProcess == null) {
            return false;
        }
        
        // Preempt if time quantum is exceeded and process is not complete
        return currentProcess.getTimeQuantumUsed() >= timeQuantum && 
               !currentProcess.isComplete();
    }
    
    public int getTimeQuantum() {
        return timeQuantum;
    }
    
    public int getAgingThreshold() {
        return agingThreshold;
    }
}
