/**
 * ProcessState.java
 * Enum representing the seven-state process model
 * 
 * State Transitions:
 * NEW -> READY (Admission)
 * READY -> RUNNING (Dispatch)
 * RUNNING -> READY (Preemption/Time Quantum Expired)
 * RUNNING -> BLOCKED (Waiting for I/O)
 * BLOCKED -> READY (I/O Complete)
 * RUNNING -> TERMINATED (Process Complete)
 * READY -> SUSPENDED_READY (Swap out ready process)
 * SUSPENDED_READY -> READY (Swap in ready process)
 * BLOCKED -> SUSPENDED_BLOCKED (Swap out blocked process)
 * SUSPENDED_BLOCKED -> SUSPENDED_READY (I/O complete while suspended)
 * SUSPENDED_BLOCKED -> BLOCKED (Swap in blocked process)
 */
public enum ProcessState {
    NEW("New"),           // Process is being created
    READY("Ready"),       // Process is waiting to be assigned to CPU
    RUNNING("Running"),   // Process is currently executing on CPU
    BLOCKED("Blocked"),   // Process is waiting for I/O or event
    SUSPENDED_READY("Suspended Ready"),   // Process is ready but swapped to disk
    SUSPENDED_BLOCKED("Suspended Blocked"), // Process is blocked and swapped to disk
    TERMINATED("Terminated"); // Process has finished execution
    
    private final String displayName;
    
    ProcessState(String displayName) {
        this.displayName = displayName;
    }
    
    public String getDisplayName() {
        return displayName;
    }
    
    @Override
    public String toString() {
        return displayName;
    }
}
