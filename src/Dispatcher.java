/**
 * Dispatcher.java
 * 
 * The Dispatcher is responsible for:
 * 1. Context Switching - Saving state of old process and loading state of new process
 * 2. Switching to user mode
 * 3. Jumping to the proper location in the user program to resume execution
 * 
 * Dispatch Latency: The time it takes for the dispatcher to stop one process
 * and start another running. This simulation models this with a small delay.
 */
public class Dispatcher {
    private final int contextSwitchTime; // Time overhead for context switch
    private ProcessControlBlock currentProcess;
    
    public Dispatcher() {
        this.contextSwitchTime = 1; // 1 time unit overhead
        this.currentProcess = null;
    }
    
    /**
     * Perform a context switch from current process to new process
     * 
     * Steps:
     * 1. Save state of current process (if any)
     * 2. Update state transitions
     * 3. Load state of new process
     * 4. Simulate context switch overhead
     * 
     * @param newProcess The process to switch to
     * @param currentTime Current system time
     * @return The time after context switch (including overhead)
     */
    public synchronized int contextSwitch(ProcessControlBlock newProcess, int currentTime) {
        // Save state of current process (if running)
        if (currentProcess != null && currentProcess.getState() == ProcessState.RUNNING) {
            // Process is being preempted - move to READY
            currentProcess.preempt();
        }
        
        // Load new process
        currentProcess = newProcess;
        
        // Dispatch: Transition from READY to RUNNING
        if (currentProcess != null) {
            currentProcess.dispatch(currentTime);
        }
        
        // Return time including context switch overhead
        return currentTime + contextSwitchTime;
    }
    
    /**
     * Execute the current process for one time unit
     * 
     * @return true if process completed, false otherwise
     */
    public synchronized boolean executeCurrentProcess() {
        if (currentProcess != null && currentProcess.getState() == ProcessState.RUNNING) {
            return currentProcess.execute();
        }
        return false;
    }
    
    /**
     * Terminate the current process
     * 
     * @param currentTime Current system time
     */
    public synchronized void terminateCurrentProcess(int currentTime) {
        if (currentProcess != null) {
            currentProcess.terminate(currentTime);
            currentProcess = null;
        }
    }
    
    /**
     * Preempt the current process (move back to ready queue)
     */
    public synchronized ProcessControlBlock preemptCurrentProcess() {
        if (currentProcess != null) {
            currentProcess.preempt();
            ProcessControlBlock preempted = currentProcess;
            currentProcess = null;
            return preempted;
        }
        return null;
    }
    
    /**
     * Get the currently running process
     */
    public synchronized ProcessControlBlock getCurrentProcess() {
        return currentProcess;
    }
    
    /**
     * Check if CPU is idle (no process running)
     */
    public synchronized boolean isIdle() {
        return currentProcess == null;
    }
    
    public int getContextSwitchTime() {
        return contextSwitchTime;
    }
}
