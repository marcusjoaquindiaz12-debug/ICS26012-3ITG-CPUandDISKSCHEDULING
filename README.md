# CPU and Disk Scheduling Simulator

ICS26012 Operating Systems, 3ITG

A Java Swing program that simulates two CPU scheduling algorithms (SJF and SRTF)
and two disk scheduling algorithms (LOOK and C-SCAN).

## Members

| Member | Algorithm | Role |
|---|---|---|
| Diaz, Marcus Joaquin S. | SRTF | Leader |
| Holganza, Daniel Lewis V. | SJF | Testing Lead |
| Ibañez, Katherine M. | LOOK | Documentation Lead |
| Tuggay, Christian Ryly R. | C-SCAN | Video Lead |

## Requirements

- Java 8 or later (JRE or JDK)
- No internet connection, database, or extra libraries needed

## How to run

1. Unzip SourceCode.zip.
2. Double-click `CPUandDiskScheduling.jar`.
3. If double-clicking does not open it, open a terminal in the same folder and run:

   ```
   java -jar CPUandDiskScheduling.jar
   ```

## Using the program

- The main menu lists the algorithms under CPU Scheduling and Disk Scheduling, plus About and Exit.
- Each screen has Load Sample Data, Reset, and a Run button.
- Press "← Main Menu" to go back.

## Source code

The `src` folder has one package per algorithm. Each has a logic class (`<Name>_Algo`)
and a screen class (`<Name>Panel`). `Main/MainMenu.java` is the starting point.

```
src/Main/MainMenu.java
src/SJF/SJF_Algo.java     src/SJF/SJFPanel.java
src/SRTF/SRTF_Algo.java   src/SRTF/SRTFPanel.java
src/LOOK/LOOK_Algo.java   src/LOOK/LOOKPanel.java
src/CSCAN/CSCAN_Algo.java src/CSCAN/CSCANPanel.java
```

Each `_Algo` class can also be run alone as a console program.

## Repository

https://github.com/marcusjoaquindiaz12-debug/ICS26012-3ITG-CPUandDISKSCHEDULING
