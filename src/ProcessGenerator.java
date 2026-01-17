import java.util.*;

/**
 * ProcessGenerator.java
 * 
 * THREAD 1: Process Arrival/Generation Module
 * 
 * Simulates new processes entering the system over time.
 * Creates processes with random priorities and burst times,
 * then adds them to the ready queue.
 * 
 * This thread runs concurrently with the CPU Scheduler thread,
 * demonstrating multi-threaded OS simulation.
 */
public class ProcessGenerator implements Runnable {
    private final Queue<ProcessControlBlock> readyQueue;
    private final List<ProcessControlBlock> allProcesses;
    private final Statistics statistics;
    private final Object queueLock;
    private volatile boolean running;
    
    private int nextPID;
    private int currentTime;
    private final int totalProcessesToGenerate;
    private final Random random;
    
    // Process generation parameters
    private final int minBurstTime = 3;
    private final int maxBurstTime = 12;
    private final int minPriority = 1;
    private final int maxPriority = 10;
    private final int arrivalInterval = 2; // New process every 2 time units
    
    public ProcessGenerator(Queue<ProcessControlBlock> readyQueue, 
                           List<ProcessControlBlock> allProcesses,
                           Statistics statistics,
                           Object queueLock,
                           int totalProcesses) {
        this.readyQueue = readyQueue;
        this.allProcesses = allProcesses;
        this.statistics = statistics;
        this.queueLock = queueLock;
        this.totalProcessesToGenerate = totalProcesses;
        this.running = true;
        this.nextPID = 1;
        this.currentTime = 0;
        this.random = new Random();
    }
    
    @Override
    public void run() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("THREAD 1: Process Generator Started");
        System.out.println("=".repeat(80));
        System.out.println("Generating " + totalProcessesToGenerate + " processes...\n");
        
        int generatedCount = 0;
        
        try {
            while (running && generatedCount < totalProcessesToGenerate) {
                // Generate a new process
                ProcessControlBlock newProcess = generateProcess();
                
                synchronized (queueLock) {
                    // Add to all processes list
                    allProcesses.add(newProcess);
                    
                    // Admit process: NEW -> READY
                    newProcess.admit();
                    
                    // Add to ready queue
                    readyQueue.add(newProcess);
                    
                    // Update statistics
                    statistics.incrementTotalProcesses();
                    
                    // Notify CPU scheduler that new process is available
                    queueLock.notifyAll();
                }
                
                // Log process creation
                System.out.printf("[T1 - Time %3d] Generated: %s\n", 
                    currentTime, newProcess);
                
                generatedCount++;
                
                // Simulate time passing before next process arrives
                if (generatedCount < totalProcessesToGenerate) {
                    Thread.sleep(100); // Simulate arrival interval
                    currentTime += arrivalInterval;
                }
            }
            
            System.out.println("\n" + "-".repeat(80));
            System.out.println("THREAD 1: Process Generator Completed");
            System.out.printf("Total processes generated: %d\n", generatedCount);
            System.out.println("-".repeat(80) + "\n");
            
        } catch (InterruptedException e) {
            System.out.println("Process Generator interrupted.");
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Generate a new process with random attributes
     * 
     * @return New ProcessControlBlock
     */
    private ProcessControlBlock generateProcess() {
        int pid = nextPID++;
        int priority = minPriority + random.nextInt(maxPriority - minPriority + 1);
        int burstTime = minBurstTime + random.nextInt(maxBurstTime - minBurstTime + 1);
        
        return new ProcessControlBlock(pid, priority, burstTime, currentTime);
    }
    
    /**
     * Stop the process generator
     */
    public void stop() {
        running = false;
    }
    
    /**
     * Check if generator is still running
     */
    public boolean isRunning() {
        return running;
    }
}
