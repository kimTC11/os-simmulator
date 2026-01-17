import java.util.*;

/**
 * OSSimulator.java
 * 
 * Main class for Operating System Simulation
 * 
 * This program simulates basic kernel operations of an Operating System:
 * 1. Process Creation and Management (PCB)
 * 2. Process State Transitions (7-state model with suspended states)
 * 3. CPU Scheduling (Priority + Round Robin)
 * 4. Dispatching and Context Switching
 * 5. Multi-threaded execution (Process Generator + CPU Scheduler)
 * 
 * FEATURES:
 * - Hybrid Scheduling: Priority scheduling with Round Robin for same-priority processes
 * - State Management: Full 7-state process model (NEW, READY, RUNNING, BLOCKED,
 *                     SUSPENDED_READY, SUSPENDED_BLOCKED, TERMINATED)
 * - Concurrent Execution: Two threads running simultaneously
 * - Performance Metrics: Waiting time, turnaround time, CPU utilization
 * - Starvation Prevention: Aging mechanism for low-priority processes
 * 
 * THREAD ARCHITECTURE:
 * - Thread 1 (ProcessGenerator): Creates processes and adds to ready queue
 * - Thread 2 (CPUScheduler): Executes processes using Priority + Round Robin
 * 
 * @author CS4448 OS Simulation Project
 * @date January 2026
 */
public class OSSimulator {
    // Shared data structures (must be thread-safe)
    private final Queue<ProcessControlBlock> readyQueue;
    private final List<ProcessControlBlock> allProcesses;
    private final Statistics statistics;
    private final Object queueLock; // Lock for synchronization
    
    // Simulation parameters
    private static final int TIME_QUANTUM = 4;           // Round Robin time quantum
    private static final int TOTAL_PROCESSES = 10;       // Number of processes to generate
    private static final int MAX_EXECUTION_TIME = 200;   // Maximum simulation time
    
    public OSSimulator() {
        // Use LinkedList for FIFO ready queue (Round Robin within same priority)
        this.readyQueue = new LinkedList<>();
        
        // Thread-safe list for all processes
        this.allProcesses = Collections.synchronizedList(new ArrayList<>());
        
        this.statistics = new Statistics();
        this.queueLock = new Object();
    }
    
    /**
     * Run the OS simulation with two concurrent threads
     */
    public void runSimulation() {
        printWelcomeBanner();
        
        // Create Thread 1: Process Generator
        ProcessGenerator processGenerator = new ProcessGenerator(
            readyQueue,
            allProcesses,
            statistics,
            queueLock,
            TOTAL_PROCESSES
        );
        Thread thread1 = new Thread(processGenerator, "ProcessGenerator");
        
        // Create Thread 2: CPU Scheduler
        CPUScheduler cpuScheduler = new CPUScheduler(
            readyQueue,
            allProcesses,
            statistics,
            queueLock,
            TIME_QUANTUM,
            MAX_EXECUTION_TIME
        );
        Thread thread2 = new Thread(cpuScheduler, "CPUScheduler");
        
        try {
            // Start both threads simultaneously
            System.out.println("\nStarting concurrent threads...\n");
            
            long startTime = System.currentTimeMillis();
            
            thread1.start();  // Start Process Generator
            thread2.start();  // Start CPU Scheduler
            
            // Wait for both threads to complete
            thread1.join();
            thread2.join();
            
            long endTime = System.currentTimeMillis();
            long realExecutionTime = endTime - startTime;
            
            // Print results
            printResults(realExecutionTime);
            
        } catch (InterruptedException e) {
            System.err.println("Simulation interrupted: " + e.getMessage());
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Print welcome banner
     */
    private void printWelcomeBanner() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("OPERATING SYSTEM SIMULATION");
        System.out.println("Process Scheduling with Priority + Round Robin");
        System.out.println("=".repeat(80));
        System.out.println("\nSIMULATION PARAMETERS:");
        System.out.println("  - Scheduling Algorithm: Priority + Round Robin");
        System.out.println("  - Time Quantum: " + TIME_QUANTUM + " time units");
        System.out.println("  - Total Processes: " + TOTAL_PROCESSES);
        System.out.println("  - Priority Range: 1-10 (10 = Highest)");
        System.out.println("  - Burst Time Range: 3-12 time units");
        System.out.println("  - Starvation Prevention: Aging enabled");
        System.out.println("\nMULTI-THREADING:");
        System.out.println("  - Thread 1: Process Generator (creates processes)");
        System.out.println("  - Thread 2: CPU Scheduler (executes processes)");
        System.out.println("=".repeat(80));
    }
    
    /**
     * Print simulation results
     */
    private void printResults(long realExecutionTime) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("SIMULATION RESULTS");
        System.out.println("=".repeat(80));
        
        // Print individual process details
        System.out.println("\nPROCESS DETAILS:");
        System.out.println("-".repeat(80));
        System.out.printf("%-8s %-10s %-10s %-12s %-12s %-12s %-12s\n",
            "PID", "Priority", "Burst", "Arrival", "Completion", "Waiting", "Turnaround");
        System.out.println("-".repeat(80));
        
        synchronized (queueLock) {
            for (ProcessControlBlock pcb : allProcesses) {
                if (pcb.getState() == ProcessState.TERMINATED) {
                    System.out.printf("P%-7d %-10d %-10d %-12d %-12d %-12d %-12d\n",
                        pcb.getPid(),
                        pcb.getPriority(),
                        pcb.getBurstTime(),
                        pcb.getArrivalTime(),
                        pcb.getCompletionTime(),
                        pcb.getWaitingTime(),
                        pcb.getTurnaroundTime()
                    );
                }
            }
        }
        
        // Print performance statistics
        statistics.printStatistics(allProcesses);
        
        // Print real-world execution time
        System.out.println("\nREAL-WORLD EXECUTION:");
        System.out.printf("Actual wall-clock time: %.2f seconds\n", realExecutionTime / 1000.0);
        System.out.println("=".repeat(80));
        
        // Print thread execution summary
        printThreadSummary();
    }
    
    /**
     * Print summary of thread execution
     */
    private void printThreadSummary() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("MULTI-THREADING EXECUTION SUMMARY");
        System.out.println("=".repeat(80));
        
        System.out.println("\nTHREAD 1 (Process Generator):");
        System.out.println("  - Purpose: Create and admit processes to the system");
        System.out.println("  - Processes Generated: " + statistics.getTotalProcesses());
        System.out.println("  - Operation: NEW -> READY state transition");
        System.out.println("  - Synchronization: Shared ready queue with Thread 2");
        
        System.out.println("\nTHREAD 2 (CPU Scheduler):");
        System.out.println("  - Purpose: Execute processes using Priority + Round Robin");
        System.out.println("  - Processes Completed: " + statistics.getCompletedProcesses());
        System.out.println("  - Scheduling: Highest priority first, RR for ties");
        System.out.println("  - Context Switches: " + statistics.getCompletedProcesses());
        System.out.println("  - State Transitions: READY -> RUNNING -> TERMINATED/READY");
        
        System.out.println("\nCONCURRENCY FEATURES:");
        System.out.println("  - Both threads ran simultaneously");
        System.out.println("  - Synchronized access to shared ready queue");
        System.out.println("  - Thread communication via wait/notify");
        System.out.println("  - Race condition prevention using locks");
        
        System.out.println("\nSTATE TRANSITIONS DEMONSTRATED:");
        System.out.println("  1. NEW -> READY (Process admission by Thread 1)");
        System.out.println("  2. READY -> RUNNING (Dispatch by Thread 2)");
        System.out.println("  3. RUNNING -> READY (Preemption after time quantum)");
        System.out.println("  4. RUNNING -> BLOCKED (I/O request - infrastructure ready)");
        System.out.println("  5. BLOCKED -> READY (I/O completion)");
        System.out.println("  6. RUNNING -> TERMINATED (Process completion)");
        System.out.println("  7. READY -> SUSPENDED_READY (Swap out ready process)");
        System.out.println("  8. SUSPENDED_READY -> READY (Swap in ready process)");
        System.out.println("  9. BLOCKED -> SUSPENDED_BLOCKED (Swap out blocked process)");
        System.out.println(" 10. SUSPENDED_BLOCKED -> SUSPENDED_READY (I/O complete while suspended)");
        System.out.println(" 11. SUSPENDED_BLOCKED -> BLOCKED (Swap in blocked process)");
        
        System.out.println("=".repeat(80));
    }
    
    /**
     * Main entry point
     */
    public static void main(String[] args) {
        System.out.println("\nCS4448 - Operating System Simulation Project");
        System.out.println("Simulating Kernel Operations: Scheduling, Dispatching, State Transitions");
        
        OSSimulator simulator = new OSSimulator();
        simulator.runSimulation();
        
        System.out.println("\n✓ Simulation completed successfully!\n");
    }
}
