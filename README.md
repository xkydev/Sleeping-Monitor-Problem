# Sleeping Monitor Problem

In a small office there is one monitor who helps one student at a time and three chairs in the hallway for waiting. Students alternate between coding and asking for help: if they arrive and the monitor is sleeping, they must wake them up; if the monitor is busy, they sit and wait in first-in, first-out (FIFO) order; and if there are no free chairs, they go back to code and return later. The challenge is to coordinate these interactions correctly using threads and semaphores, avoiding race conditions and guaranteeing order.

- 1 monitor who helps one student at a time.
- 3 hallway chairs (waiting capacity = 3).
- N students alternating between coding and asking for help.
- If there are no students, the monitor sleeps until someone arrives and wakes them up.
- Arrival order in the hallway is respected (FIFO).

## Requirements

- Java 21 installed and available on PATH (javac/java).

## Build and run

```bash
# Compile
javac -d out $(find src -name "*.java")

# Run (args: <num_students> <seconds>)
java -cp out edu.icesi.so.monitor.Main 5 20
```

## Parameters

- First argument: number of students (default 5)
- Second argument: simulation duration in seconds (default 20s)

## Expected output

Logs with timestamps indicating:

- Student arrivals and hallway chair occupancy
- When the monitor sleeps/wakes up
- Start and end of each help session

## Team

- Ricardo Medina Sterling - A00369009
- Juan David Quintero - A00399438
