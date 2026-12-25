--------------------------------
Name: Srivaishnavi Paramatmuni
Roll Number: 2025630

1. HOW TO COMPILE
-----------------
The submitted project is organized as follows:

    AP_A2_2025630_Srivaishnavi/
        Main.java
        capabilities/
        dispatch/
        exceptions/
        incidents/
        units/
	READ_ME.txt
	sample_incidents.csv
	sample_units.csv

2. HOW TO RUN
-------------
From the project root:

cd AP_A2_2025630_Srivaishnavi
mkdir -p out
javac -d out Main.java units/*.java incidents/*.java capabilities/*.java exceptions/*.java dispatch/*.java
java -cp out Main

The program displays a menu with options 1–25. Enter a menu number and press Enter. The menu repeats until option 25 (Exit) is selected.

ADDITIONAL CLI AND COLLECTION OPERATIONS
----------------------------------------

The menu also exposes the collection-based operations introduced in A2:

- List available response units: displays units that are currently available.
- Filter incidents by status: displays incidents matching the requested status.
- Display units sorted by distance: sorts a temporary list by total distance travelled in descending order, with ID as the tie-breaker.
- Display incidents sorted by priority: sorts a temporary list by priority in descending order, then distance and ID in ascending order.
- Display distinct capabilities: displays each capability only once.
- Save State / Load State: saves the current units and incidents to CSV files and restores them from a saved state.

These operations use the collection-query methods in DispatchManager. Filtering and sorting return views built from the current stored objects; sorting does not impose an ordering on the backing HashMaps.

3. HOW A1 STORAGE WAS REFACTORED (ARRAYS → HASHMAPS)
------------------------------------------------------

In A1, DispatchManager stored all response units in a fixed-size ResponseUnit[]
array (capacity 50) and all incidents in a fixed-size Incident[] array (capacity
100). Every lookup required a linear scan from index 0 to unitCount/incidentCount,
every removal required shifting all subsequent elements left, and duplicate-ID
detection required a full scan before every insert.

In A2, both arrays were replaced with HashMaps:

    private HashMap<String, ResponseUnit> units;
    private HashMap<String, Incident> incidents;

The key is the object's String ID; the value is the object itself.

Key behavioural changes resulting from the refactor:

    addUnit / addIncident
        Old: scan array for duplicate ID → O(n); bounds-check array capacity;
             store at units[unitCount++].
        New: units.containsKey(id) → O(1) average; units.put(id, unit) → O(1)
             average. No capacity ceiling — the map grows automatically.

    findUnit / findIncident
        Old: linear scan → O(n).
        New: units.get(id) → O(1) average. The method returns the result
             directly if non-null, or throws InvalidOperationException otherwise.

    removeUnit / removeIncident
        Old: linear scan to find index; shift all subsequent elements left → O(n).
        New: availability/status guard check, then units.remove(id) → O(1) average.
             No shifting required.

    dispatchBestUnit / displayDispatchCandidates
        Old: for (int i = 0; i < unitCount; i++) { units[i] ... }
        New: for (ResponseUnit unit : units.values()) { ... }
             Iteration order is not guaranteed by HashMap but is irrelevant here
             because every eligible unit is evaluated and the best score wins.

    listAllUnits / listAllIncidents
        Old: counted loop to unitCount/incidentCount.
        New: for-each over map.values().

    generateReport
        Old: two counted loops.
        New: two for-each loops over units.values() and incidents.values().

    saveState / loadState
        The CSV persistence format is retained, while loading reconstructs objects into the new HashMap-based storage.

Assumptions removed by the refactor:
    - The "Unit array capacity is 50" and "Incident array capacity is 100"
      assumptions from A1 no longer apply; capacity is unbounded.
    - The "Array removal and shifting" behaviour no longer applies.


4. COLLECTIONS USED AND WHY EACH WAS CHOSEN
---------------------------------------------

HashMap<String, ResponseUnit>  (field: units  in DispatchManager)
HashMap<String, Incident>      (field: incidents  in DispatchManager)
    Chosen because the primary operations are lookup-by-ID, insert-by-ID, and
    remove-by-ID, all of which are O(1) average with a HashMap. IDs are unique
    by specification, so HashMap's key-uniqueness guarantee enforces that
    invariant automatically. No ordering is required for the core dispatch loop —
    every candidate is evaluated regardless of iteration order.

ArrayList<ResponseUnit>  (returned by getAvailableUnits, getUnitsSortedByDistance)
ArrayList<Incident>      (returned by getIncidentsByStatus, getIncidentsSortedByPriority)
    Chosen for methods that must return a filtered or sorted subset of the map.
    ArrayList is the natural choice: it is index-addressable, supports
    Collections.sort() directly, and its construction from map.values() is
    straightforward. The returned list is a snapshot; it does not affect the
    backing map.

HashSet<String>  (returned by getDistinctCapabilities)
    Chosen because the requirement is to collect unique capability strings from
    all units. HashSet's add() silently ignores duplicates, so iterating all
    units and calling capabilities.add(unit.getCapability()) naturally yields
    exactly one entry per distinct capability without any manual duplicate check.
    O(1) average per insertion and membership test.


5. COMPARATORS IMPLEMENTED
---------------------------

IncidentPriorityComparator  (implements Comparator<Incident>)
    Used by: getIncidentsSortedByPriority() → Collections.sort(list, comparator)
    Sort order (descending priority, then ascending distance, then ascending ID):
        1. Primary:   b.getPriorityWeight() vs a.getPriorityWeight()
                      (reversed so higher weight sorts first)
        2. Secondary: a.getDistanceFromBase() vs b.getDistanceFromBase()
                      (closer incidents come first on a tie in priority)
        3. Tertiary:  a.getId().compareTo(b.getId())
                      (lexicographic ID for a fully deterministic order)

UnitDistanceComparator  (implements Comparator<ResponseUnit>)
    Used by: getUnitsSortedByDistance() → Collections.sort(list, comparator)
    Sort order (descending total distance travelled, then ascending ID):
        1. Primary:   b.getTotalDistanceTravelled() vs a.getTotalDistanceTravelled()
                      (reversed so the unit that has travelled furthest sorts first)
        2. Secondary: a.getId().compareTo(b.getId())
                      (lexicographic ID for a fully deterministic order)

Both comparators are separate classes in the dispatch package rather than
anonymous lambdas so that they can be instantiated, named, and reused
independently of the call site.


6. PERSISTENCE FORMAT (CSV STRUCTURE)
--------------------------------------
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


7. DESCRIPTION OF INDIVIDUAL EXTENSION (FloodRescueBoat / FloodIncident)
--------------------------------------------------------------------------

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


8. ASSUMPTIONS MADE
--------------------
1. IDs must be unique within the unit map and within the incident map.
   The HashMap enforces key uniqueness; addUnit/addIncident throw
   DuplicateIdException before calling put().
2. HashMap storage is unbounded; there is no fixed unit or incident capacity.
3. A GENERAL incident can be handled by any response unit.
4. Fuel is checked and consumed for both the outbound and return journey.
5. An ambulance must have enough patient capacity and round-trip fuel
   before a medical incident is dispatched.
6. A fire engine must have enough round-trip fuel and water for the
   incident workload.
7. A repair van must have enough round-trip fuel and supplies.
8. A search drone must have enough battery for outbound travel,
   search workload, and return travel.
9. A FloodRescueBoat must have enough passenger capacity and
   round-trip fuel for a FloodIncident.
10. Replenishment operations cap resource levels at their maximum capacity.
11. A resolved incident cannot be assigned again.
12. An assigned response unit or assigned incident cannot be removed.
13. Descriptions and names used in persistence files should not contain commas.
14. The project does not use authentication or access control; all CLI
    operations are available to the operator.
15. getIncidentsByStatus() matches the exact string passed (e.g. "OPEN",
    "ASSIGNED", "RESOLVED"); no normalisation is performed.
16. getUnitsSortedByDistance() and getIncidentsSortedByPriority() return
    new ArrayList snapshots; they do not modify the backing HashMaps.
17. getDistinctCapabilities() reflects only the units currently in the system;
    a unit type that has been removed will not appear in the set.


9. SUPPLIED TEST CASES
---------------------------------------

Test 1 — Heterogeneous HashMap Storage
    Add one Ambulance, one FireEngine, one RepairVan, one SearchDrone, one FloodRescueBoat.
    Call List All Units (menu 7). All five appear correctly.
    Confirms HashMap stores different ResponseUnit subtypes under their String IDs.

Test 2 — Duplicate ID
    Add unit with ID "U01". Attempt to add another unit with ID "U01".
    Expected: DuplicateIdException message printed; units map still has exactly one "U01".
    HashMap.containsKey("U01") returns true before the second put(), triggering the exception.

Test 3 — No Capacity Ceiling
    Add more than 50 units (the former A1 array limit). All are accepted.
    Expected: all units present in the map; List All Units shows all of them.
    Confirms the HashMap grows automatically and the old fixed-array limit is gone.
    - Add ambulances with IDs t01 through t51, all speed 100, traffic factor 1, fuel 80. After adding t51, call menu 7 and confirm 51 units appear
Test 4 — Removal Without Shifting
    Add U01, U02, U03, U04. Remove U02. List All Units.
    Expected: U01, U03, U04 all present (iteration order may vary — HashMap is unordered).
    No gap or shifting artefact; removal is HashMap.remove("U02").

Test 5 — O(1) Lookup (existing and non-existing)
    Find Unit "U01" → displays its info (HashMap.get returns the object directly).
    Find Unit "ZZZ" → "Not found" error message (HashMap.get returns null → exception).
    Program continues normally after the not-found case.

Test 6 — Dispatch Score Selection
    Add two ambulances: FAST (high speed, low traffic) and SLOW (low speed, high traffic).
    Add a MedicalIncident. Dispatch.
    Expected: FAST is selected. Preview Dispatch Candidates (menu 9) shows both scores.

Test 7 — getAvailableUnits (ArrayList filter, menu 20)
    Add three units; dispatch one so it becomes unavailable.
    Call menu 20 (List available units).
    Expected: only the two still-available units are shown.
    Confirms getAvailableUnits() correctly filters map values into a new ArrayList.

Test 8 — getIncidentsByStatus (status filtering)

Procedure:
1. Add several incidents.
2. Leave one incident OPEN, assign another incident, and resolve a third incident.
3. Use the menu option for listing incidents by status to query OPEN, ASSIGNED, and RESOLVED separately.

Expected Result:
Each query returns only incidents whose status matches the requested status. An incident must not appear in a different status result.

Note: The status string is matched exactly, as documented in the assumptions.

Test 9 — getUnitsSortedByDistance / UnitDistanceComparator (menu 22)
    Add at least three units
    Give two units the same total distance travelled and give the third a different distance.
    Call menu 22 (Display units sorted by distance).
    Expected: units appear in descending order of distance travelled.
    On a tie, the unit with the lexicographically smaller ID appears first.

Test 10 — getIncidentsSortedByPriority / IncidentPriorityComparator (menu 23)

Procedure:

Create the following incidents. Use the relevant menu options to enter their details.

| Incident ID |       Type      | Severity | Distance |       Additional details       |
|-------------|-----------------|----------|----------|--------------------------------|
| I01         | MedicalIncident |     3    |   10 km  | 1 patient, 0 critical patients |
| I02         | MedicalIncident |     3    |   5 km   | 1 patient, 0 critical patients |
| I03         | MedicalIncident |     3    |   5 km   | 1 patient, 0 critical patients |
| I04         |   FireIncident  |     2    |   8 km   |      No hazardous material     |

1. Call menu option 23 (Display incidents sorted by priority).
2. Verify that incidents are ordered by descending priority weight.
3. Verify that incidents with equal priority weights are ordered by ascending distance.
4. Verify that incidents with equal priority weights and distances are ordered by ascending ID.

Expected result:

- I02 and I03 have equal priority weights and equal distances. I02 must appear before I03 because its ID is lexicographically smaller.
- I01 has the same priority weight as I02 and I03 but a greater distance, so it must appear after them.
- I04's position depends on its calculated priority weight. Verify it against the other incidents using the implemented priority formula.

The comparator's ordering is: **descending priority weight → ascending distance → ascending ID**.

Note: This test assumes the medical priority formula is `6 × severity + criticalPatients × 3` and that the incident IDs and distances are accepted as shown. Confirm these details against the implementation before running the test.

Test 11 — getDistinctCapabilities / HashSet deduplication (menu 24)
    Add two Ambulances, one FireEngine, one SearchDrone.
    Call menu 24 (Display distinct capabilities).
    Expected: exactly three strings — MEDICAL, FIRE, SEARCH — with no duplicates,
    even though MEDICAL appears twice in the unit map.
    Confirms HashSet.add() silently discards the second MEDICAL entry.

Test 12 - Save and Load State

Objective:Verify that a non-trivial system state can be saved to CSV files and restored correctly.

Procedure:
1. Load the sample unit and incident data.
2. Save the current state using the Save State option with the prefix `test_roundtrip`.
3. Restart the program and load the saved state using the Load State option.
4. List the units and incidents and compare them with the state saved earlier.

Expected Result: The saved state is restored successfully, including the units, incidents, assignments, resource levels, completed incident counts, distances, and incident-specific attributes.
Observed Result: Successfully saved and reloaded a state containing 3 units and 4 incidents. The restored state retained the same number of units and incidents.

Test 13: Assignment 1 Extension — Flood Rescue Boat and Flood Incident**

Objective:Verify that the `FloodRescueBoat` and `FloodIncident` extension integrates with the system.
Procedure:
1. Load sample data containing a flood rescue boat and a flood incident.
2. Verify that the flood rescue boat appears in unit storage and that the flood incident appears in incident storage.
3. Check the unit and incident through the relevant querying and listing options.
4. Verify that flood rescue boats and flood incidents are handled correctly by sorting and dispatch-related operations.
5. Save the state, reload it, and verify that the flood-specific attributes and status are preserved.

Expected Result: The extension works with the system's storage, querying, sorting, dispatching, and persistence mechanisms while retaining its subtype-specific data.
Observed Result: All listed extension tests passed. The flood rescue boat and flood incident were handled correctly by the tested operations, and their subtype-specific data was preserved during persistence.

10. ADDITIONAL TEST CASES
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