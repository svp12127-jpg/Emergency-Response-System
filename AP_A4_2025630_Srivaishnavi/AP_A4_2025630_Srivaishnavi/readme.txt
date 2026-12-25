1. STUDENT NAME AND ROLL NUMBER
--------------------------------
Name: Srivaishnavi Paramatmuni
Roll Number: 2025630

2. EXACT COMPILATION COMMAND
-----------------------------
After extracting the ZIP, open a terminal in the AP_A4_2025630_Srivaishnavi/ folder and navigate to the src/ directory:

    cd src

Run the following compilation command:

    javac -d out Main.java EmergencyResponseGUI.java StatusPanel.java IncidentResponseTask.java units/*.java incidents/*.java capabilities/*.java exceptions/*.java dispatch/*.java

This compiles all Java source files and places the generated .class files in the out/ directory.


3. EXACT EXECUTION COMMAND
---------------------------

From the same src/ directory, execute the GUI application using:

    java -cp out EmergencyResponseGUI

This launches the Emergency Response Control Centre GUI.


4. PACKAGE AND WORKING DIRECTORY INFORMATION
---------------------------------------------

The submitted ZIP contains a src/ directory holding all Java source files, packages, and the out/ directory.
The working directory must be AP_A4_2025630_Srivaishnavi/src/ for both compilation and execution.
The source files are organised into the following packages:

    units/          - ResponseUnit subclasses (Ambulance, FireEngine, etc.)
    incidents/      - Incident subclasses (MedicalIncident, FireIncident, etc.)
    dispatch/       - DispatchManager, DispatchPolicy, comparators
    capabilities/   - FuelPowered, BatteryPowered, PatientCarrier, etc.
    exceptions/     - InvalidOperationException, DuplicateIdException, etc.

EmergencyResponseGUI, IncidentResponseTask, StatusPanel, and Main are in the default package (directly inside src/).

5. CLASS IMPLEMENTING RUNNABLE
-------------------------------
    IncidentResponseTask

6. WHAT HAPPENS INSIDE run()
-----------------------------

The run() method performs the following steps:

1. Calls Thread.sleep(delayMs) to simulate the response unit
   handling the incident for the configured delay (3000 ms
   in the current GUI implementation).

2. If the sleep completes normally, calls
   manager.resolveIncident(incidentId) to resolve the incident.

3. If Thread.sleep() is interrupted, catches
   InterruptedException and restores the interrupted status
   using Thread.currentThread().interrupt(). The incident is
   not resolved and remains in its current ASSIGNED state.

4. If resolution fails for another reason, the exception is
   caught and the failure is reported.

5. After either successful completion, interruption, or failure,
   schedules the completion callback using
   SwingUtilities.invokeLater(). This ensures that GUI updates
   happen on the Swing event-dispatch thread.

7. HOW A RESPONSE SIMULATION IS STARTED
-----------------------------------------
The user enters an incident ID in the "Response Simulation" panel and clicks
the "Start Response" button. The button's ActionListener calls
startResponseSimulation() which:

    1. Checks the incident exists and its status is "ASSIGNED" — rejects
       with a status message if it is OPEN or RESOLVED.
    2. Checks activeSimulations does not already contain the ID — rejects
       with a status message if a simulation is already running for it.
    3. Adds the ID to activeSimulations.
    4. Creates an IncidentResponseTask (Runnable) with the DispatchManager,
       incident ID, delay, and an onComplete callback.
    5. Creates a new Thread with that Runnable.
    6. Calls thread.start() — NOT thread.run() — so the work executes in
       a separate background thread, leaving the Swing EDT free.

8. SIMULATED DELAY RULE
------------------------
The delay is fixed at 3000 milliseconds (3 seconds) for all incidents.
This value is long enough for the evaluator to start a second simulation
before the first finishes, clearly demonstrating concurrent execution.

9. SYNCHRONIZATION
------------------------------------------
The shared unit and incident data structures are managed by `DispatchManager`.

The following operations are synchronized:
- dispatchBestUnit() — prevents simultaneous dispatch operations from modifying shared unit and incident state.
- resolveIncident() — ensures that incident resolution and the associated unit updates happen atomically with respect to other synchronized manager operations.
- Other methods that access or modify the shared collections are also synchronized.

The `activeSimulations` HashSet in `EmergencyResponseGUI` is separately protected using `synchronized(activeSimulations)` when simulations are started and completed.
This prevents concurrent modifications to the set when multiple response simulations are running.
Note: Some manager methods return references to the underlying mutable unit and incident objects. Synchronization protects the manager operations themselves, but does not automatically protect accesses made directly through those returned objects outside the manager.

10. HOW DUPLICATE SIMULATIONS ARE PREVENTED
---------------------------------------------
A HashSet<String> field called activeSimulations tracks the IDs of incidents
whose simulations are currently running. Before creating a thread,
startResponseSimulation() checks:

    synchronized (activeSimulations) {
        if (activeSimulations.contains(id)) {
            simStatusLabel.setText("Simulation already running for " + id);
            return;
        }
        activeSimulations.add(id);
    }

If the ID is already present, the method returns immediately and no new
thread is created. The ID is removed from the set inside the onComplete
callback after the incident is resolved, so a completed incident can be
re-simulated if needed (though a RESOLVED incident will be rejected by
the ASSIGNED status check).

11. HOW THE BACKGROUND THREAD CAUSES THE SWING GUI TO REFRESH
---------------------------------------------------------------
After the background task finishes, it calls:

   SwingUtilities.invokeLater(() -> onComplete.accept(result));

This schedules the completion callback on the Swing event-dispatch
thread (EDT).

The callback:
- Removes the incident ID from activeSimulations.
- Calls refreshStatus() to update the Live System Status panel.
- Updates the simulation status label.
- Appends the completion message to the System Output area.

The background thread does not directly modify Swing components.
All GUI updates are performed on the EDT, keeping the interface
responsive while simulations run.

12. HOW INTERRUPTEDEXCEPTION IS HANDLED
-----------------------------------------
The Thread.sleep() call in run() is wrapped in a try-catch.

If the thread is interrupted:
- InterruptedException is caught.
- Thread.currentThread().interrupt() restores the interrupted status.
- The incident is not resolved.
- The completion callback is still scheduled using
  SwingUtilities.invokeLater().

The incident remains in its current ASSIGNED state. The callback
runs on the EDT so that the GUI can update its simulation status.

13. SAVE/LOAD POLICY WHILE THREADS ARE ACTIVE
-----------------------------------------------
Saving and loading are not permitted while response simulations are active.

Before saving, the application checks whether any simulations are running.
If there are active simulations, the save operation is rejected and the
user is shown a message. The same restriction applies to loading: the
application prevents loading a saved state while response simulations
are still running.

Once all active simulations have completed, saving and loading become
available again.

This policy prevents the model from being saved or replaced while
background threads are modifying its state. It also avoids inconsistencies
that could occur if the model were loaded while existing simulation
threads were still running.

Background threads themselves are not saved, since they exist only
in memory and cannot be serialised. After loading a saved state, no
background threads are restarted automatically.

14. INSTRUCTIONS FOR REPRODUCING THE TWO-CONCURRENT-RESPONSE TEST
-------------------------------------------------------------------
Follow these steps to demonstrate overlapping simulations and
independent completion.

Step 1 — Add two response units:

   Tab: Add Unit
   Unit 1: ID=U01, Name=Amb1, Speed=100, Type=AMBULANCE,
           Traffic Factor=1, Fuel Level=80

   Unit 2: ID=U02, Name=Fire1, Speed=80, Type=FIRE ENGINE,
           Traffic Factor=1, Fuel Level=150, Water Level=3000

Step 2 — Add two incidents:

   Tab: Add Incident
   Incident 1: ID=I01, Description=cardiac, Distance=5,
               Type=MEDICAL, Severity=3,
               Patient Count=1, Critical Patients=0

   Incident 2: ID=I02, Description=housefire, Distance=5,
               Type=FIRE, Severity=2,
               Affected Area=100, Hazardous Material=unchecked

Step 3 — Dispatch both incidents:

   Dispatch Operations panel → enter I01 → click Dispatch
   Expected: U01 is assigned to I01.

   Dispatch Operations panel → enter I02 → click Dispatch
   Expected: U02 is assigned to I02.

Step 4 — Start the simulations with a short delay between them:

   1. Response Simulation panel → enter I01 → click Start Response.
   2. Wait approximately 1.5 seconds.
   3. Enter I02 → click Start Response.

   Each simulation runs in its own background Thread.
   Since each simulation has a 3-second delay, their execution
   periods overlap.

Step 5 — Verify independent completion:

   I01 should resolve approximately 3 seconds after its simulation
   starts, while I02 should still be running.

   I02 should resolve approximately 3 seconds after its own
   simulation starts.

   The System Output should show successful resolution messages
   for both I01 and I02.

Step 6 — Verify that the GUI remains responsive:

   While both simulations are running, use the View menu to open
   All Units or All Incidents.

   The GUI should remain usable without freezing or waiting for
   the background simulations to finish.

Step 7 — Verify the final state:

   All Units:
   U01 — Available: true
   U02 — Available: true

   All Incidents:
   I01 — RESOLVED
   I02 — RESOLVED

   Live System Status:
   Available = 2
   Busy = 0
   Open = 0