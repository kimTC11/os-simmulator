import java.util.List;

/**
 * Statistics.java
 * 
 * Collects and calculates performance metrics for the OS simulation
 * Tracks CPU utilization, average waiting time, turnaround time, etc.
 */
public class Statistics {
    private int totalProcesses;
    private int completedProcesses;
    private int totalWaitingTime;
    private int totalTurnaroundTime;
    private int totalResponseTime;
    private int contextSwitches;
    private int totalExecutionTime;
    
    public Statistics() {
        this.totalProcesses = 0;
        this.completedProcesses = 0;
        this.totalWaitingTime = 0;
        this.totalTurnaroundTime = 0;
        this.totalResponseTime = 0;
        this.contextSwitches = 0;
        this.totalExecutionTime = 0;
    }
    
    public synchronized void incrementTotalProcesses() {
        totalProcesses++;
    }
    
    public synchronized void recordCompletedProcess(ProcessControlBlock pcb) {
        completedProcesses++;
        totalWaitingTime += pcb.getWaitingTime();
        totalTurnaroundTime += pcb.getTurnaroundTime();
        totalResponseTime += pcb.getResponseTime();
    }
    
    public synchronized void incrementContextSwitches() {
        contextSwitches++;
    }
    
    public synchronized void setTotalExecutionTime(int time) {
        this.totalExecutionTime = time;
    }
    
    public double getAverageWaitingTime() {
        return completedProcesses > 0 ? (double) totalWaitingTime / completedProcesses : 0;
    }
    
    public double getAverageTurnaroundTime() {
        return completedProcesses > 0 ? (double) totalTurnaroundTime / completedProcesses : 0;
    }
    
    public double getAverageResponseTime() {
        return completedProcesses > 0 ? (double) totalResponseTime / completedProcesses : 0;
    }
    
    public double getCPUUtilization(int totalBurstTime) {
        return totalExecutionTime > 0 ? (double) totalBurstTime / totalExecutionTime * 100 : 0;
    }
    
    public double getThroughput() {
        return totalExecutionTime > 0 ? (double) completedProcesses / totalExecutionTime : 0;
    }
    
    public synchronized void printStatistics(List<ProcessControlBlock> allProcesses) {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("SYSTEM PERFORMANCE STATISTICS");
        System.out.println("=".repeat(80));
        
        int totalBurstTime = allProcesses.stream()
            .mapToInt(ProcessControlBlock::getBurstTime)
            .sum();
        
        System.out.printf("Total Processes Created:     %d\n", totalProcesses);
        System.out.printf("Processes Completed:          %d\n", completedProcesses);
        System.out.printf("Context Switches:             %d\n", contextSwitches);
        System.out.printf("Total Execution Time:         %d time units\n", totalExecutionTime);
        
        // Count processes in different states
        long terminatedCount = allProcesses.stream()
            .filter(p -> p.getState() == ProcessState.TERMINATED).count();
        long suspendedReadyCount = allProcesses.stream()
            .filter(p -> p.getState() == ProcessState.SUSPENDED_READY).count();
        long suspendedBlockedCount = allProcesses.stream()
            .filter(p -> p.getState() == ProcessState.SUSPENDED_BLOCKED).count();
        
        if (suspendedReadyCount > 0 || suspendedBlockedCount > 0) {
            System.out.printf("Suspended Ready Processes:    %d\n", suspendedReadyCount);
            System.out.printf("Suspended Blocked Processes:  %d\n", suspendedBlockedCount);
        }
        
        System.out.println("-".repeat(80));
        System.out.printf("Average Waiting Time:         %.2f time units\n", getAverageWaitingTime());
        System.out.printf("Average Turnaround Time:      %.2f time units\n", getAverageTurnaroundTime());
        System.out.printf("Average Response Time:        %.2f time units\n", getAverageResponseTime());
        System.out.printf("CPU Utilization:              %.2f%%\n", getCPUUtilization(totalBurstTime));
        System.out.printf("Throughput:                   %.2f processes/time unit\n", getThroughput());
        System.out.println("=".repeat(80));
    }
    
    public int getCompletedProcesses() {
        return completedProcesses;
    }
    
    public int getTotalProcesses() {
        return totalProcesses;
    }
}
