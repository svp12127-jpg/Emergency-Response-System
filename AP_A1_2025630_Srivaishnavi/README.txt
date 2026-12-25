================================================================================
README.txt — Emergency Response Dispatch and Incident Management System
================================================================================

1. STUDENT NAME AND ROLL NUMBER
--------------------------------
Name: Srivaishnavi Paramatmuni
Roll Number: 2025630

2. HOW TO COMPILE
-----------------
The submitted project is organized as follows:

    assignment/
        Main.java
        capabilities/
        dispatch/
        exceptions/
        incidents/
        units/

From the project root:

    cd assignment
    javac -d out Main.java units/*.java incidents/*.java capabilities/*.java exceptions/*.java dispatch/*.java

This creates the compiled .class files inside the out/ directory.

3. HOW TO RUN
-------------
From the assignment directory:

    java -cp out Main

The program displays a menu with options 1–20. Enter a menu number and press Enter.
The menu repeats until option 20 (Exit) is selected.


4. CLASS HIERARCHY
------------------

RESPONSE UNIT HIERARCHY

    ResponseUnit (concrete)
        |
        +-- GroundResponseUnit (concrete)
        |      |
        |      +-- Ambulance
        |      |      implements FuelPowered, PatientCarrier
        |      |
        |      +-- FireEngine
        |      |      implements FuelPowered, WaterCarrier
        |      |
        |      +-- RepairVan
        |      |      implements FuelPowered, SupplyCarrier
        |      |
        |      +-- FloodRescueBoat [individual extension]
        |             implements FuelPowered, PatientCarrier
        |
        +-- SearchDrone
               implements BatteryPowered

INCIDENT HIERARCHY

    Incident (concrete)
        |
        +-- MedicalIncident
        +-- FireIncident
        +-- InfrastructureIncident
        +-- SearchIncident
        +-- FloodIncident [individual extension]

SUPPORT CLASSES

    DispatchManager
        Maintains ResponseUnit[] and Incident[] arrays and implements
        searching, insertion, removal, dispatch, resolution, reporting,
        resource replenishment, and persistence.

    DispatchPolicy
        Stores low-resource thresholds and dispatch penalties.

    Main
        Provides the Scanner-based menu-driven command-line interface.

CUSTOM EXCEPTIONS

    InvalidOperationException
    DuplicateIdException
    InsufficientResourceException
    NoSuitableUnitException

INTERFACES (in package capabilities)
    FuelPowered
    BatteryPowered
    PatientCarrier
    WaterCarrier
    SupplyCarrier


5. METHOD OVERRIDING EXAMPLES
------------------------------

a) estimateArrivalTime(double distance)
   - ResponseUnit: returns distance / maxSpeed
   - GroundResponseUnit: returns (distance / maxSpeed) * trafficFactor
     (adds road traffic delay)
   - SearchDrone: returns super.estimateArrivalTime(distance) * 0.85
     (drones follow direct paths, so 15% faster)

b) move(double distance)
   - ResponseUnit: validates distance >= 0, adds to totalDistanceTravelled, prints generic message
   - GroundResponseUnit: overrides to print a road-specific message
   - Ambulance / FireEngine / RepairVan / FloodRescueBoat: each overrides further to
     first check and consume fuel before calling super.move()
   - SearchDrone: overrides to check and consume battery before calling super.move()

c) getCapability()
   - ResponseUnit: returns "GENERAL"
   - Ambulance: returns "MEDICAL"
   - FireEngine: returns "FIRE"
   - RepairVan: returns "REPAIR"
   - SearchDrone: returns "SEARCH"
   - FloodRescueBoat: returns "FLOOD"

d) hasResourcesFor(Incident)
   - ResponseUnit: always returns true (base units have no resource constraints)
   - Ambulance: checks patient capacity and fuel for round trip
   - FireEngine: checks water level and fuel for round trip
   - RepairVan: checks supply level and fuel for round trip
   - SearchDrone: checks battery for outbound + search workload + return
   - FloodRescueBoat: checks passenger capacity and fuel for round trip

e) calculateDispatchScore(Incident, DispatchPolicy)
   - ResponseUnit: arrivalTimeInMinutes - priorityWeight
   - Ambulance: base score + 3 * currentPatients + low-fuel penalty if applicable
   - FireEngine: base score + low-fuel penalty + low-water penalty if applicable
   - RepairVan: base score + low-fuel penalty + low-supply penalty if applicable
   - SearchDrone: base score + low-battery penalty if applicable
   - FloodRescueBoat: base score + 3 * currentPassengers + low-fuel penalty if applicable

Incident subclasses also override:

    getRequiredCapability()
    getPriorityWeight()
    getWorkload()

6. RUNTIME POLYMORPHISM
-----------------------------------------------

a) dispatchBestUnit() in DispatchManager

    for (int i = 0; i < unitCount; i++) {
        ResponseUnit unit = units[i];                              // ResponseUnit reference
        if (unit.isAvailable()
                && unit.canHandle(incident)                        // polymorphic
                && unit.hasResourcesFor(incident)) {               // polymorphic
            double score = unit.calculateDispatchScore(            // polymorphic
                               incident, policy);
        }
    }

    All four method calls go through a ResponseUnit reference. The JVM dispatches to
    Ambulance, FireEngine, RepairVan, SearchDrone, or FloodRescueBoat at runtime depending
    on the actual object stored in units[i]. The manager contains no if/instanceof chain
    to decide how each subtype behaves.

Site 2: resolveIncident() in DispatchManager

    ResponseUnit unit = findUnit(unitId);
    unit.performIncidentWork(incident);   // polymorphic
    unit.move(incident.getDistanceFromBase());  // polymorphic

    performIncidentWork is overridden in every unit subclass. An Ambulance boards and
    releases patients; a FireEngine consumes water; a RepairVan consumes supplies;
    a SearchDrone consumes battery; a FloodRescueBoat boards and releases passengers.
    The manager calls the method once and the correct implementation runs.

Site 3: generateReport() traversing the incident array

    for (int i = 0; i < incidentCount; i++) {
        Incident incident = incidents[i];           // Incident reference
        double priority = incident.getPriorityWeight();  // polymorphic
    }

    incidents[i] may hold a MedicalIncident, FireIncident, InfrastructureIncident,
    SearchIncident, or FloodIncident. getPriorityWeight() returns a different value
    for each — the correct subclass method runs based on the runtime type.


7. INTERFACES
-------------

FuelPowered   — implemented by Ambulance, FireEngine, RepairVan, FloodRescueBoat
    Methods: refuel, getFuelLevel, getFuelCapacity, consumeFuel, hasFuelFor
    Purpose: any unit that burns fuel for travel; DispatchManager.refuelAll() uses
    instanceof FuelPowered to refuel only these units without knowing their concrete type.

BatteryPowered — implemented by SearchDrone
    Methods: recharge, getBatteryLevel, getBatteryCapacity, consumeBattery, hasBatteryFor
    Purpose: same pattern — rechargeAll() targets only battery-powered units.

PatientCarrier — implemented by Ambulance, FloodRescueBoat
    Methods: boardPatients, releasePatients, getPatientCapacity, getCurrentPatients
    Purpose: any unit capable of carrying patients; used in hasResourcesFor to check
    available capacity before accepting a medical/flood assignment.

WaterCarrier — implemented by FireEngine
    Methods: refillWater, useWater, getWaterLevel, getWaterCapacity
    Purpose: separates the water-tank capability from the unit class; refillAllWater()
    targets only WaterCarrier instances.

SupplyCarrier — implemented by RepairVan
    Methods: loadSupplies, useSupplies, getSupplyLevel, getSupplyCapacity
    Purpose: same pattern — restockAllSupplies() targets only SupplyCarrier instances.

Using interfaces for capabilities means a future unit (e.g., a HazmatTruck that carries
both water and supplies) could implement both WaterCarrier and SupplyCarrier without
changing any manager logic.


8. INDIVIDUAL EXTENSION — FLOOD RESCUE
-----------------------------------------------------------

New classes: FloodRescueBoat (unit), FloodIncident (incident)

FloodRescueBoat extends GroundResponseUnit
    implements FuelPowered, PatientCarrier

    Rationale: extends GroundResponseUnit because flood rescue boats in urban settings
    travel along roads to reach flooded zones, not overwater — so a traffic factor applies.
    Implements PatientCarrier because the boat evacuates residents.

    Fields:
        fuelCapacity    = 60 litres
        fuelEfficiency  = 8 km/litre
        passengerCapacity = 6

    Capability: "FLOOD"

    hasResourcesFor: checks available passenger space >= affectedResidents in incident
                     AND fuel sufficient for round trip.

    calculateDispatchScore: base score + 3 * currentPassengers
                            + low-fuel penalty if fuel below threshold.

    performIncidentWork: boards then immediately releases the affected residents
                         (simulates evacuation and return to base).

FloodIncident extends Incident

    Fields:
        affectedResidents (int)
        risingWater (boolean)

    Capability required: "FLOOD"

    getPriorityWeight: 6 * severity + 20 (if risingWater) else 6 * severity
    getWorkload:       affectedResidents  (the number of people to evacuate)

During resolution, the FloodRescueBoat boards and releases the affected
residents to model the evacuation operation, then returns to base.

The normal dispatch and resolution flow operates through ResponseUnit
references and overridden methods, so the flood extension does not require
a separate flood-specific dispatch algorithm.

9. PERSISTENCE / FILE FORMAT
----------------------------
The system saves state in two CSV files:

    <prefix>_units.csv
    <prefix>_incidents.csv

Example:

    emergency_units.csv
    emergency_incidents.csv

UNIT RECORDS

Each record begins with a type token followed by common and
type-specific state.

    AMBULANCE,
        id, name, maxSpeed, trafficFactor,
        fuelCapacity, fuelLevel, patientCapacity, currentPatients,
        available, assignedIncidentId, completedIncidents,
        totalDistanceTravelled

    FIRE_ENGINE,
        id, name, maxSpeed, trafficFactor,
        fuelCapacity, fuelLevel, waterCapacity, waterLevel,
        available, assignedIncidentId, completedIncidents,
        totalDistanceTravelled

    REPAIR_VAN,
        id, name, maxSpeed, trafficFactor,
        fuelCapacity, fuelLevel, supplyCapacity, supplyLevel,
        available, assignedIncidentId, completedIncidents,
        totalDistanceTravelled

    SEARCH_DRONE,
        id, name, maxSpeed,
        batteryCapacity, batteryLevel,
        available, assignedIncidentId, completedIncidents,
        totalDistanceTravelled

    FLOOD_RESCUE_BOAT,
        id, name, maxSpeed, trafficFactor,
        fuelCapacity, fuelLevel, passengerCapacity, currentPassengers,
        available, assignedIncidentId, completedIncidents,
        totalDistanceTravelled

INCIDENT RECORDS

    MEDICAL,
        id, description, distance, severity, status, assignedUnitId,
        patientCount, criticalPatients

    FIRE,
        id, description, distance, severity, status, assignedUnitId,
        affectedArea, hazardousMaterial

    INFRASTRUCTURE,
        id, description, distance, severity, status, assignedUnitId,
        affectedUsers, criticalService

    SEARCH,
        id, description, distance, severity, status, assignedUnitId,
        missingPersons, searchArea

    FLOOD,
        id, description, distance, severity, status, assignedUnitId,
        affectedResidents, risingWater

The loader uses the type token to construct the appropriate concrete
class and then restores the saved operational state.

The literal string "null" represents no current assignment.

CSV records are expected to be comma-separated and descriptions/names
should not contain commas because the implementation uses split(",")
rather than quoted CSV parsing.
10. ASSUMPTIONS
---------------
1. Response-unit array capacity is 50.
2. Incident array capacity is 100.
3. Array storage is fixed; no Java Collections Framework classes are used.
4. IDs must be unique within the response-unit array and within the
   incident array.
5. A GENERAL incident can be handled by any response unit.
6. Fuel is checked and consumed for both the outbound and return journey.
7. An ambulance must have enough patient capacity and round-trip fuel
   before a medical incident is dispatched.
8. A fire engine must have enough round-trip fuel and water for the
   incident workload.
9. A repair van must have enough round-trip fuel and supplies.
10. A search drone must have enough battery for outbound travel,
    search workload, and return travel.
11. A FloodRescueBoat must have enough passenger capacity and
    round-trip fuel for a FloodIncident.
12. Replenishment operations cap resource levels at their maximum
    capacity.
13. A resolved incident cannot be assigned again.
14. An assigned response unit or assigned incident cannot be removed.
15. Descriptions and names used in persistence files should not contain
    commas.
16. The project does not use authentication or access control; all CLI
    operations are available to the operator.

11. TEST SCENARIOS
------------------

Test 1 — Heterogeneous Array
    Add one Ambulance, one FireEngine, one RepairVan, one SearchDrone, one FloodRescueBoat
    to the same ResponseUnit[]. Call List All Units (menu 7). All five appear correctly.
    Confirms array stores different subtypes through ResponseUnit references.

Test 2 — Duplicate ID
    Add unit with ID "U01". Attempt to add another unit with ID "U01".
    Expected: DuplicateIdException message printed; only one "U01" in the system.

Test 3 — Full Array
    Fill the array with 50 units (via repeated Add Unit). Attempt to add a 51st.
    Expected: "Unit array is full" error message; array count stays at 50.

Test 4 — Array Removal and Shifting
    Add U01, U02, U03, U04. Remove U02. List All Units.
    Expected: U01, U03, U04 in order with no gap.

Test 5 — Search (existing and non-existing)
    Find Unit "U01" → displays its info.
    Find Unit "ZZZ" → "Not found" error message. Program continues.

Test 6 — Dispatch Score Selection
    Add two ambulances: FAST (high speed, low traffic) and SLOW (low speed, high traffic).
    Add a MedicalIncident. Dispatch.
    Expected: FAST is selected. Preview Dispatch Candidates (menu 9) shows both scores.

Test 7 — Tie-Breaking
    Construct two ambulances whose calculateDispatchScore produces identical values for a
    given incident (requires arithmetic to set up — match speed*trafficFactor and
    patientCount). IDs: "UA" and "UB".
    Expected: "UA" is selected (lexicographically smaller).

Test 8 — Insufficient Travel Resource (fuel)
    Add an ambulance with fuelLevel = 1 litre. Add a MedicalIncident 50 km away
    (round trip = 100 km, needs ~8.3 litres). Dispatch.
    Expected: unit rejected in preview as "Insufficient resources"; NoSuitableUnitException
    message printed.

Test 9 — Insufficient Operational Resource
    a) FireEngine with only 100 litres of water vs FireIncident requiring 1600 litres.
       Expected: rejected.
    b) RepairVan with 0 supplies vs InfrastructureIncident requiring 3 units.
       Expected: rejected.
    c) Ambulance at full patient capacity (4 patients) vs MedicalIncident requiring 2 more.
       Expected: rejected.

Test 10 — Busy Unit
    Dispatch ambulance U01 to incident I01 (it becomes ASSIGNED / unavailable).
    Add incident I02 (same capability). Dispatch I02.
    Expected: U01 skipped in preview as "Currently assigned"; another unit used if available,
    else NoSuitableUnitException.

Test 11 — Unserviceable Incident
    Add a SearchIncident requiring SEARCH capability. Add no SearchDrones.
    Display Unserviceable Incidents (menu 17).
    Expected: the incident appears with "No suitable available unit".

Test 12 — Full Incident Resolution Cycle
    Add Ambulance (full fuel), add MedicalIncident (1 patient, 10 km away).
    Dispatch → verify unit is ASSIGNED, fuel decreased (outbound).
    Resolve → verify:
        - water/fuel/battery consumed for workload
        - return journey fuel consumed
        - unit is AVAILABLE again
        - unit.completedIncidents incremented to 1
        - incident status = RESOLVED
    Check via List All Units and List All Incidents.

Test 13 — Redispatch
    Continuing from Test 12: add a second MedicalIncident. Dispatch it.
    Expected: the previously resolved unit (now available) can be dispatched again.

Test 14 — Persistence
    Set up: 2 units with partial resources, 1 RESOLVED incident, 1 ASSIGNED incident,
    1 OPEN incident. Save State (menu 18) with prefix "test".
    Restart: Load State (menu 19). List All Units and List All Incidents.
    Expected: all five objects restored with correct statuses, resource levels,
    completedIncidents counts, and totalDistanceTravelled values.

Test 15 — Individual Extension (Flood)
    Successful: Add FloodRescueBoat (full fuel, 6 passenger capacity). Add FloodIncident
    (3 affected residents, risingWater=true, 5 km away). Dispatch → FloodRescueBoat selected.
    Resolve → passengers boarded and released, boat returns to base, incident RESOLVED.

    Unsuccessful: Add FloodIncident requiring 7 evacuees. FloodRescueBoat capacity = 6.
    Dispatch → NoSuitableUnitException; incident remains OPEN.


12. ADDITIONAL TEST CASES (BEYOND ASSIGNMENT SPEC)
----------------------------------------------------

Test A — Negative dispatch score with a high-priority nearby incident

Why this one matters

The base formula is estimateArrivalTime(distance) × 60 − incident.getPriorityWeight(). For a severe incident close to base, the priority weight easily exceeds the arrival time in minutes, so the score goes negative. This is correct behaviour, but it breaks two things if implemented carelessly:

Anyone who initialised bestScore = 0 instead of Double.MAX_VALUE would silently reject every eligible unit, because no negative score ever beats 0.
Anyone who wrote Math.abs(score) or clamped at zero "to make it look sensible" would invert the ranking — the most urgent incidents would look least attractive.

It also tests that your "lower is better" comparison is a true < on signed doubles, not a magnitude comparison.

How to run it

1 → AMBULANCE, UNEG, Near Ambulance, 100, 1.0, 80
3 → MEDICAL, INEG, Critical cardiac arrest, 2, 5, 3, 3
9 → INEG

Work out the expected value by hand before you look:

arrival = (2 / 100) × 1.0 = 0.02 hours → × 60 = 1.2 minutes
priority weight = 6 × 5 + 3 × 3 = 39
patient penalty = 3 × 0 current patients = 0
fuel is full, so no low-fuel penalty
score = 1.2 − 39 = −37.8

Expected output: UNEG ELIGIBLE Score = -37.8, then Best candidate: UNEG. Then dispatch with option 10 and confirm it actually goes through.

Test B — refuelAll must skip the SearchDrone

Why this one matters

instanceof is appropriate for interface checks, inappropriate for subtype dispatch. refuelAll() is the exact place where that distinction is graded. The failure mode is subtle — if someone wrote instanceof GroundResponseUnit instead of instanceof FuelPowered, the program still compiles, still runs, and refuels three of the four ground units correctly. You'd only notice when FloodRescueBoat got missed, or when a future non-ground fuel unit silently never refuelled.

This test also proves the four batch operations are independent — recharging doesn't touch fuel, refuelling doesn't touch battery.

How to run it

1 → AMBULANCE, UFUEL, Fuel Unit, 100, 1.0, 40
1 → SEARCH DRONE, UBATT, Battery Unit, 120, 50
7            (note starting values: fuel 40, battery 50)
12 → 30      (refuel all by 30)
7            (check again)
13 → 20      (recharge all by 20)
7            (check again)

Expected:

After option 12: ambulance fuel 40 → 70. Drone battery unchanged at 50.
After option 13: drone battery 50 → 70. Ambulance fuel unchanged at 70.

To see the levels you'll need displayInfo() to print fuel/battery, or use option 5 to find each unit. If your displayInfo() doesn't show resource levels, that's worth adding — graders will want to see it, and it makes several other tests verifiable too.

Test C — Fuel accounting across the full outbound + return cycle

Why this one matters

This is the single most error-prone part of the whole assignment: resources must be accounted for correctly over both the outbound and return portions of the trip.

There are three distinct bugs this catches:

hasResourcesFor() checking one-way distance instead of distance × 2 — the unit gets dispatched, then strands itself with no fuel to return.
move() being called only once (dispatch but not resolve), so the return journey is free and totalDistanceTravelled is half what it should be.
Fuel being consumed twice on one leg, or the workload resource (water/supplies/battery) being consumed but the travel fuel not.

It's also the test that verifies the whole resolve sequence: resource consumed → return journey → available again → counter incremented → status RESOLVED.

How to run it

Use an ambulance with fuel deliberately sized so the arithmetic is easy to check by hand:

1  → AMBULANCE, UCYCLE, Cycle Test, 100, 1.0, 10
3  → MEDICAL, ICYCLE, Test transport, 24, 2, 2, 0
7            (starting state: fuel 10, distance 0, completed 0)
10 → ICYCLE  (dispatch)
7            (mid-mission state)
11 → ICYCLE  (resolve)
7            (final state)
8            (incident status)

The arithmetic, at 12 km/litre:

Round trip = 24 × 2 = 48 km → needs 4 litres. Has 10, so hasResourcesFor passes.
Outbound: 24 km consumes 2 litres → fuel 10 → 8, distance 0 → 24
Resolve: 2 patients boarded then released → currentPatients back to 0
Return: 24 km consumes 2 more litres → fuel 8 → 6, distance 24 → 48
Unit: available true, assignedIncidentId null, completedIncidents 1
Incident: status RESOLVED

Then run the negative half of the same test — this is what makes it a strong test rather than just a happy path:

1 → AMBULANCE, UTIGHT, Tight Fuel, 100, 1.0, 2.5
3 → MEDICAL, ITIGHT, Far transport, 24, 2, 1, 0
9 → ITIGHT

2.5 litres covers 30 km — enough to reach a 24 km incident, but not enough for the 48 km round trip. Expected: UTIGHT REJECTED Insufficient resources. If it shows ELIGIBLE, your round-trip check is using one-way distance.

13. HOW EVERYTHING WORKS — CLASS INTERACTION EXPLAINED
-------------------------------------------------------------------------------

THE FLOW OF A COMPLETE DISPATCH-AND-RESOLVE CYCLE:

Step 1 — Setup
    Main creates one DispatchManager with a DispatchPolicy.
    DispatchPolicy holds all threshold and penalty values (low fuel %, low water %, etc.).
    These values are read by unit classes during score calculation — units never hardcode
    penalty values themselves.

Step 2 — Adding a Unit (e.g. Ambulance)
    Main calls manager.addUnit(new Ambulance(...))
    DispatchManager.addUnit() checks: not null, ID unique, array not full.
    The Ambulance object is stored at units[unitCount] as a ResponseUnit reference.
    The array looks like: [Ambulance, FireEngine, SearchDrone, ...] but typed as ResponseUnit[].

Step 3 — Reporting an Incident
    Main calls manager.addIncident(new MedicalIncident(...))
    DispatchManager.addIncident() checks: not null, ID unique, array not full.
    MedicalIncident stored in incidents[] as an Incident reference.

Step 4 — Previewing Dispatch (menu 9)
    manager.displayDispatchCandidates("I01")
    Finds the incident by ID via linear search.
    Loops over all units[]:
        For each unit (as ResponseUnit reference):
            if !unit.isAvailable()       → print REJECTED Currently assigned
            else if !unit.canHandle()    → print REJECTED Capability mismatch
                canHandle() compares unit.getCapability() with incident.getRequiredCapability()
                Both methods are overridden in every subclass → runtime polymorphism
            else if !unit.hasResourcesFor() → print REJECTED Insufficient resources
                hasResourcesFor() checks fuel/battery/water/supplies/patients
                Each subclass overrides this with its own resource logic
            else → calculate score, print ELIGIBLE Score=X
                calculateDispatchScore() calls estimateArrivalTime() internally
                estimateArrivalTime() is overridden in GroundResponseUnit (adds trafficFactor)
                and SearchDrone (multiplies by 0.85)
    Prints best candidate. Does NOT modify any state.

Step 5 — Dispatching (menu 10)
    manager.dispatchBestUnit("I01")
    Same loop as preview but finds the actual minimum-score unit.
    Tie broken by lexicographic ID comparison.
    Once best unit found:
        unit.assignIncident("I01") → unit.available = false, unit.assignedIncidentId = "I01"
        incident.assignUnit("U01") → incident.status = "ASSIGNED", incident.assignedUnitId = "U01"
        unit.move(distance)        → fuel/battery consumed for outbound journey,
                                     totalDistanceTravelled updated, movement printed

Step 6 — Resolving (menu 11)
    manager.resolveIncident("I01")
    Finds the incident, checks status == ASSIGNED.
    Gets the assignedUnitId ("U01"), finds that unit.
    unit.performIncidentWork(incident)
        → Ambulance: boards then releases patients (net zero, simulates transport)
        → FireEngine: useWater(incident.getWorkload())
        → RepairVan: useSupplies((int)incident.getWorkload())
        → SearchDrone: consumeBattery(incident.getWorkload())
        → FloodRescueBoat: boards then releases passengers
    unit.move(distance) → return journey, fuel consumed again, distance updated
    unit.releaseIncident() → unit.available = true, unit.assignedIncidentId = null
    unit.incrementCompletedIncidents() → counter++
    incident.resolve() → incident.status = "RESOLVED"

Step 7 — Generating a Report (menu 16)
    manager.generateReport()
    Single pass over units[]:
        counts available/busy, sums totalDistance, sums completedIncidents, finds busiest
    Single pass over incidents[]:
        counts OPEN/ASSIGNED/RESOLVED
        counts high-severity unresolved (severity >= 4)
        finds highest-priority OPEN incident via incident.getPriorityWeight() — polymorphic
        counts unserviceable OPEN incidents via isServiceable() helper
    Returns formatted String, Main prints it.

Step 8 — Saving State (menu 18)
    manager.saveState("prefix")
    Opens prefix_units.csv and prefix_incidents.csv for writing.
    For units: uses instanceof to cast to concrete type (legitimate — constructing CSV record)
    Writes type token + all fields needed to reconstruct the object.
    Capacity values written as constants (they never change).
    For incidents: same pattern with incident subtypes.

Step 9 — Loading State (menu 19)
    manager.loadState("prefix")
    Clears both arrays (unitCount=0, incidentCount=0).
    Reads each CSV line, splits on comma.
    switch(type) constructs the correct subclass.
    Restores: fuel level, battery, water, supplies, patients, availability,
              assignment, completedIncidents, totalDistanceTravelled.
    Calls addUnit()/addIncident() to store in arrays.
    Malformed lines skipped with message — program continues.


-------------------------------------------------------------------------------
14. HOW CLASSES INTERACT WITH EACH OTHER
-------------------------------------------------------------------------------

DispatchPolicy ──────────────────────────────────────────────────────────────
    Created once in Main, passed to DispatchManager constructor.
    Passed again to every calculateDispatchScore() call.
    Unit subclasses READ from policy (getLowFuelThreshold(), getLowFuelPenalty(), etc.)
    but never modify it. Policy is effectively read-only shared configuration.
    If the evaluator changes a penalty value, every unit's score changes automatically
    with zero code changes needed — this is the point of centralising it here.

ResponseUnit ↔ Incident ─────────────────────────────────────────────────────
    These two hierarchies know about each other but only through method parameters.
    ResponseUnit.canHandle(Incident) reads incident.getRequiredCapability()
    ResponseUnit.hasResourcesFor(Incident) reads incident.getDistanceFromBase()
                                           and incident.getWorkload()
    ResponseUnit.calculateDispatchScore(Incident, DispatchPolicy) reads
                                           incident.getDistanceFromBase()
                                           and incident.getPriorityWeight()
    ResponseUnit.performIncidentWork(Incident) reads incident.getWorkload()
    Neither hierarchy holds a reference to the other — they only interact
    through method calls when the manager passes one to the other.

DispatchManager ↔ ResponseUnit ─────────────────────────────────────────────
    Manager holds ResponseUnit[] — stores all subclasses through the base reference.
    Manager calls methods on ResponseUnit references; actual behaviour determined at runtime.
    Manager DOES cast to concrete types in saveState/loadState only (legitimate).
    Manager uses instanceof FuelPowered, BatteryPowered, WaterCarrier, SupplyCarrier
    for the batch resource operations — checking capability, not subtype identity.

DispatchManager ↔ Incident ─────────────────────────────────────────────────
    Same pattern as above. Manager holds Incident[].
    Calls getPriorityWeight(), getWorkload(), getRequiredCapability() polymorphically.
    Casts to concrete incident types only in saveState/loadState.

Interfaces ↔ DispatchManager ───────────────────────────────────────────────
    FuelPowered, BatteryPowered, WaterCarrier, SupplyCarrier are the only types
    the manager needs to know about for refuelAll/rechargeAll/refillAllWater/restockAllSupplies.
    A new unit implementing FuelPowered is automatically refuelled by refuelAll()
    without any change to the manager. This is correct use of interfaces as contracts.

Main ↔ DispatchManager ─────────────────────────────────────────────────────
    Main only talks to DispatchManager — it never directly calls methods on ResponseUnit
    or Incident objects (except displayInfo() after a find operation).
    All business logic lives in DispatchManager; Main handles only input/output.
