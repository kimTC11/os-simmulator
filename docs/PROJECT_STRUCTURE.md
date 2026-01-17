# Project Structure

## Directory Organization

```
os-sim/
│
├── README.md                   # Main project documentation
├── .gitignore                  # Git ignore patterns
├── compile.sh                  # Compilation script
├── run.sh                      # Execution script
│
├── docs/                       # Documentation files
│   ├── CLASS_DIAGRAM.md        # UML class diagrams
│   ├── PROJECT_SUMMARY.md      # Project summary and checklist
│   ├── PROJECT_STRUCTURE.md    # This file (structure documentation)
│   ├── QUICK_START.md          # Quick start guide
│   ├── SOLARIS_DESCRIPTION.md  # Solaris threading architecture
│   └── STATE_TRANSITIONS.md    # State transition diagrams
│
├── src/                        # Java source files
│   ├── ProcessState.java       # 7-state process model enum
│   ├── ProcessControlBlock.java # PCB implementation
│   ├── Statistics.java         # Performance metrics
│   ├── Scheduler.java          # Priority + Round Robin scheduler
│   ├── Dispatcher.java         # Context switching & execution
│   ├── CPUScheduler.java       # Thread 2 - CPU execution
│   ├── ProcessGenerator.java   # Thread 1 - Process creation
│   └── OSSimulator.java        # Main entry point
│
└── bin/                        # Compiled .class files (generated)
    ├── ProcessState.class
    ├── ProcessControlBlock.class
    ├── Statistics.class
    ├── Scheduler.class
    ├── Dispatcher.class
    ├── CPUScheduler.class
    ├── ProcessGenerator.class
    └── OSSimulator.class
```

## File Descriptions

### Root Directory

| File | Description |
|------|-------------|
| **README.md** | Complete project documentation, features, and usage instructions |
| **.gitignore** | Git ignore patterns for compiled files, IDE files, etc. |
| **compile.sh** | Script to compile all Java source files into `bin/` |
| **run.sh** | Script to run the simulation (compiles if needed) |

### docs/ Directory

| File | Purpose |
|------|---------|
| **CLASS_DIAGRAM.md** | UML class diagrams showing relationships |
| **PROJECT_SUMMARY.md** | Project completion checklist and summary |
| **PROJECT_STRUCTURE.md** | This file - project organization |
| **QUICK_START.md** | Quick reference for running the project |
| **SOLARIS_DESCRIPTION.md** | Detailed Solaris threading architecture |
| **STATE_TRANSITIONS.md** | Visual state transition diagrams |

### src/ Directory

| File | Component | Role |
|------|-----------|------|
| **ProcessState.java** | Core | Enum for 7 process states |
| **ProcessControlBlock.java** | Core | PCB data structure |
| **Statistics.java** | Core | Performance metrics tracking |
| **Scheduler.java** | Scheduler | Priority + Round Robin algorithm |
| **Dispatcher.java** | Scheduler | Context switching operations |
| **CPUScheduler.java** | Scheduler | Thread 2 - CPU execution module |
| **ProcessGenerator.java** | Generator | Thread 1 - Process creation module |
| **OSSimulator.java** | Main | Main entry point and controller |

## Build & Run

### Option 1: Using Scripts (Recommended)

```bash
# Compile
./compile.sh

# Run
./run.sh

# Or just run (auto-compiles if needed)
./run.sh
```

### Option 2: Manual Commands

```bash
# Compile manually
javac -d bin -sourcepath src src/*.java

# Run manually
cd bin && java OSSimulator
```

## Class Dependencies

```
OSSimulator (Main)
    ├─→ ProcessGenerator (Thread 1)
    │      ├─→ ProcessControlBlock
    │      ├─→ ProcessState
    │      └─→ Statistics
    │
    └─→ CPUScheduler (Thread 2)
           ├─→ Scheduler
           │      └─→ ProcessControlBlock
           ├─→ Dispatcher
           │      ├─→ ProcessControlBlock
           │      └─→ ProcessState
           ├─→ ProcessControlBlock
           ├─→ ProcessState
           └─→ Statistics
```

## Development Workflow

1. **Edit** source files in `src/`
2. **Compile** using `./compile.sh`
3. **Run** using `./run.sh`
4. **Documentation** is in `docs/`
5. **Compiled files** go to `bin/` (git-ignored)

## Adding New Features

1. Add/modify source files in `src/`
2. Update relevant documentation in `docs/`
3. Recompile with `./compile.sh`
4. Test with `./run.sh`
5. Update this structure document if adding new directories

## Clean Build

```bash
# Remove all compiled files
rm -rf bin/*

# Recompile
./compile.sh
```

---

*Project Structure - CS4448 OS Simulation - January 2026*
