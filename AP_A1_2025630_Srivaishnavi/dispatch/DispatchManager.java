package dispatch;

import capabilities.*;
import exceptions.InvalidOperationException;
import exceptions.DuplicateIdException;
import exceptions.NoSuitableUnitException;
import incidents.*;
import units.*;
import java.io.*;

public class DispatchManager {
    private ResponseUnit[] units;
    private Incident[] incidents;
    private int unitCount;
    private int incidentCount;
    private DispatchPolicy policy;

    public DispatchManager(int maxUnits, int maxIncidents, DispatchPolicy policy){
        this.units= new ResponseUnit[maxUnits];
        this.incidents=new Incident[maxIncidents];
        this.unitCount=0;
        this.incidentCount=0;
        this.policy=policy;
    }
    public void addUnit(ResponseUnit unit) throws InvalidOperationException, DuplicateIdException{
        if(unit==null){
            throw new InvalidOperationException("Unit cannot be null");
        }
        if (unitCount >= units.length) {
            throw new InvalidOperationException("Unit array is full");
        }
        for (int i = 0; i < unitCount; i++) {
            if (units[i].getId().equals(unit.getId())) {
                throw new DuplicateIdException("Unit ID already exists: " + unit.getId());
            }
        }
        units[unitCount]=unit;
        unitCount++;
    }

    public void addIncident(Incident incident)throws InvalidOperationException, DuplicateIdException{
        if(incident==null){
            throw new InvalidOperationException("Incident cannot be null");
        }
        if (incidentCount >= incidents.length) {
            throw new InvalidOperationException("Incident array is full");
        }
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getId().equals(incident.getId())) {
                throw new DuplicateIdException("Incident ID already exists: " + incident.getId());
            }
        }
        incidents[incidentCount]=incident;
        incidentCount++;
    }

    public ResponseUnit findUnit(String id) throws InvalidOperationException{
        for(int i=0;i<unitCount;i++){
            if(units[i].getId().equals(id)){
                return units[i];
            }
        }
        throw new InvalidOperationException("Not found");
    }
    public Incident findIncident(String id) throws InvalidOperationException{
        for(int i=0;i<incidentCount;i++){
            if(incidents[i].getId().equals(id)){
                return incidents[i];
            }
        }
        throw new InvalidOperationException("Not found");
    }

    public void removeUnit(String id) throws InvalidOperationException{
        ResponseUnit find=findUnit(id);
        if (!find.isAvailable()) {
            throw new InvalidOperationException("Cannot remove a unit that is currently assigned");
        }
        int index = -1;
        for (int i = 0; i < unitCount; i++) {
            if (units[i].getId().equals(id)) {
                index = i;
                break;
            }
        }
        for (int j = index; j < unitCount - 1; j++) {
            units[j] = units[j + 1];
        }
        units[unitCount - 1] = null;
        unitCount--;
    }

    public void removeIncident(String id) throws InvalidOperationException{
        Incident find=findIncident(id);
        if (find.getStatus().equals("ASSIGNED")) {
            throw new InvalidOperationException("Cannot remove an incident that is currently assigned");
        }
        int index = -1;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getId().equals(id)) {
                index = i;
                break;
            }
        }
        for (int j = index; j < incidentCount - 1; j++) {
            incidents[j] = incidents[j + 1];
        }
        incidents[incidentCount - 1] = null;
        incidentCount--;
    }

    public ResponseUnit dispatchBestUnit(String incidentId) throws InvalidOperationException,NoSuitableUnitException{
        Incident incident = findIncident(incidentId);
        if (!incident.getStatus().equals("OPEN")) {
            throw new InvalidOperationException("Incident is not open");
        }
        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for(int i=0;i<unitCount;i++){
            ResponseUnit unit = units[i];
            if (unit.isAvailable() && unit.canHandle(incident) && unit.hasResourcesFor(incident)) {
                double score = unit.calculateDispatchScore(incident, policy);
                if (bestUnit == null ||
                        score < bestScore ||
                        (score == bestScore &&
                                unit.getId().compareTo(bestUnit.getId()) < 0)) {

                    bestScore = score;
                    bestUnit = unit;
                }
            }
        }
        if (bestUnit == null) {
            throw new NoSuitableUnitException("No suitable unit found for incident: " + incidentId);
        }
        bestUnit.assignIncident(incidentId);
        incident.assignUnit(bestUnit.getId());
        bestUnit.move(incident.getDistanceFromBase());
        return bestUnit;
    }
    public void displayDispatchCandidates(String incidentId) throws InvalidOperationException{
        Incident incident = findIncident(incidentId);
        System.out.println("Incident: " + incident.getId());
        System.out.println("Description: " + incident.getDescription());
        System.out.println("Severity: " + incident.getSeverity());
        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for (int i = 0; i < unitCount; i++) {
            ResponseUnit unit = units[i];
            if (!unit.isAvailable()) {
                System.out.println(unit.getId() + " REJECTED Currently assigned");
            } else if (!unit.canHandle(incident)) {
                System.out.println(unit.getId() + " REJECTED Capability mismatch");
            } else if (!unit.hasResourcesFor(incident)) {
                System.out.println(unit.getId() + " REJECTED Insufficient resources");
            } else {
                double score = unit.calculateDispatchScore(incident, policy);
                System.out.println(unit.getId() + " ELIGIBLE Score = " + score);
                if (score < bestScore ||
                        (score==bestScore && bestUnit!=null &&
                                unit.getId().compareTo(bestUnit.getId())<0)) {
                    bestScore=score;
                    bestUnit=unit;
                }
            }
        }
        if (bestUnit!=null) {
            System.out.println("Best candidate: " + bestUnit.getId());
        } else {
            System.out.println("No suitable unit found");
        }
    }

    public void resolveIncident(String incidentId) {

        Incident incident = findIncident(incidentId);

        if (!incident.getStatus().equals("ASSIGNED")) {
            throw new InvalidOperationException(
                    "Incident must be ASSIGNED before it can be resolved."
            );
        }

        String unitId = incident.getAssignedUnitId();

        if (unitId == null) {
            throw new InvalidOperationException(
                    "No response unit is assigned to this incident."
            );
        }

        ResponseUnit unit = findUnit(unitId);
        unit.performIncidentWork(incident);
        unit.move(incident.getDistanceFromBase());
        unit.releaseIncident();
        unit.incrementCompletedIncidents();
        incident.resolve();
    }

    public void refuelAll(double amount) throws InvalidOperationException {
        for (int i = 0; i < unitCount; i++) {
            if (units[i] instanceof FuelPowered) {
                ((FuelPowered) units[i]).refuel(amount);
            }
        }
    }

    public void rechargeAll(double amount) throws InvalidOperationException{
        for (int i = 0; i < unitCount; i++) {
            if (units[i] instanceof BatteryPowered) {
                ((BatteryPowered) units[i]).recharge(amount);
            }
        }
    }

    public void refillAllWater(double amount)throws InvalidOperationException{
        for (int i = 0; i < unitCount; i++) {
            if (units[i] instanceof WaterCarrier) {
                ((WaterCarrier) units[i]).refillWater(amount);
            }
        }
    }

    public void restockAllSupplies(int amount)throws InvalidOperationException{
        for (int i = 0; i < unitCount; i++) {
            if (units[i] instanceof SupplyCarrier) {
                ((SupplyCarrier) units[i]).loadSupplies(amount);
            }
        }
    }
    private boolean isServiceable(Incident incident) {
        for (int j = 0; j < unitCount; j++) {
            if (units[j].isAvailable() &&
                    units[j].canHandle(incident) &&
                    units[j].hasResourcesFor(incident)) {
                return true;
            }
        }
        return false;
    }
    public String generateReport() {
        StringBuilder report = new StringBuilder();
        int available = 0, busy = 0;
        int open = 0, assigned = 0, resolved = 0;
        int highSeverityUnresolved = 0;
        double totalDistance = 0;
        int totalCompleted = 0;
        int unserviceableCount = 0;
        ResponseUnit busiestUnit = null;

        for (int i = 0; i < unitCount; i++) {
            if (units[i].isAvailable()) available++;
            else busy++;
            totalDistance += units[i].getTotalDistanceTravelled();
            totalCompleted += units[i].getCompletedIncidents();
            if (busiestUnit == null ||
                    units[i].getCompletedIncidents() > busiestUnit.getCompletedIncidents()) {
                busiestUnit = units[i];
            }
        }
        report.append("Total response units: "+ unitCount+"\n");
        report.append("Available units: "+available+"\n");
        report.append("Busy units: "+busy+"\n");
        report.append("Total distance travelled: "+totalDistance+"\n");
        report.append("Total completed incidents: "+totalCompleted+"\n");
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getStatus().equals("OPEN")) {
                open++;
                if (!isServiceable(incidents[i])) {
                    unserviceableCount++;
                }
            } else if (incidents[i].getStatus().equals("ASSIGNED")) {
                assigned++;
            } else if (incidents[i].getStatus().equals("RESOLVED")) {
                resolved++;
            }
            if (!incidents[i].getStatus().equals("RESOLVED") && incidents[i].getSeverity() >= 4) {
                highSeverityUnresolved++;
            }
        }
        Incident highestPriority = null;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getStatus().equals("OPEN")) {
                if (highestPriority == null ||
                        incidents[i].getPriorityWeight() > highestPriority.getPriorityWeight()) {
                    highestPriority = incidents[i];
                }
            }
        }
        report.append("Open incidents: "+open+"\n");
        report.append("Assigned incidents: "+assigned+"\n");
        report.append("Resolved incidents: "+resolved+"\n");
        report.append("High severity unresolved (4-5): "+highSeverityUnresolved+"\n");
        report.append("Currently unserviceable incidents: "+unserviceableCount+"\n");
        String topIncident = "None";
        if (highestPriority != null) {
            topIncident = highestPriority.getId();
        }
        report.append("Highest priority open incident: "+topIncident+"\n");
        String busiestId = "None";
        if (busiestUnit != null) {
            busiestId = busiestUnit.getId();
        }
        report.append("Busiest unit: "+busiestId+"\n");
        return report.toString();
    }

    public void displayUnserviceableIncidents(){
        System.out.println("Currently Unserviceable Incidents");
        boolean unserviceable = false;
        for (int i = 0; i < incidentCount; i++) {
            if (incidents[i].getStatus().equals("OPEN") && !isServiceable(incidents[i])) {
                System.out.println(incidents[i].getId() + " " +
                        incidents[i].getRequiredCapability() + " No suitable available unit");
                unserviceable = true;
            }
        }
        if (!unserviceable) {
            System.out.println("All open incidents are currently serviceable");
        }
    }

    public void listAllUnits() {
        if (unitCount == 0) {
            System.out.println("No units in system.");
            return;
        }
        for (int i = 0; i < unitCount; i++) {
            units[i].displayInfo();
        }
    }

    public void listAllIncidents() {
        if (incidentCount == 0) {
            System.out.println("No incidents in system.");
            return;
        }
        for (int i = 0; i < incidentCount; i++) {
            incidents[i].displayInfo();
        }
    }
    public void saveState(String prefix) throws IOException {
        BufferedWriter uw = new BufferedWriter(new FileWriter(prefix + "_units.csv"));
        for (int i = 0; i < unitCount; i++) {
            ResponseUnit u = units[i];
            if (u instanceof Ambulance) {
                Ambulance a = (Ambulance) u;
                uw.write(String.format("AMBULANCE,%s,%s,%.2f,%.2f,%.2f,%.2f,%d,%d,%b,%s,%d,%.2f\n",
                        a.getId(), a.getName(), a.getMaxSpeed(), a.getTrafficFactor(),
                        a.getFuelCapacity(), a.getFuelLevel(), a.getPatientCapacity(), a.getCurrentPatients(),
                        a.isAvailable(), a.getAssignedIncidentId(), a.getCompletedIncidents(), a.getTotalDistanceTravelled()));
            } else if (u instanceof FireEngine) {
                FireEngine fe = (FireEngine) u;
                uw.write(String.format("FIRE_ENGINE,%s,%s,%.2f,%.2f,%.2f,%.2f,%.2f,%.2f,%b,%s,%d,%.2f\n",
                        fe.getId(), fe.getName(), fe.getMaxSpeed(), fe.getTrafficFactor(),
                        fe.getFuelCapacity(), fe.getFuelLevel(), fe.getWaterCapacity(), fe.getWaterLevel(),
                        fe.isAvailable(), fe.getAssignedIncidentId(), fe.getCompletedIncidents(), fe.getTotalDistanceTravelled()));
            } else if (u instanceof RepairVan) {
                RepairVan rv = (RepairVan) u;
                uw.write(String.format("REPAIR_VAN,%s,%s,%.2f,%.2f,%.2f,%.2f,%d,%d,%b,%s,%d,%.2f\n",
                        rv.getId(), rv.getName(), rv.getMaxSpeed(), rv.getTrafficFactor(),
                        rv.getFuelCapacity(), rv.getFuelLevel(), rv.getSupplyCapacity(), rv.getSupplyLevel(),
                        rv.isAvailable(), rv.getAssignedIncidentId(), rv.getCompletedIncidents(), rv.getTotalDistanceTravelled()));
            } else if (u instanceof SearchDrone) {
                SearchDrone sd = (SearchDrone) u;
                uw.write(String.format("SEARCH_DRONE,%s,%s,%.2f,%.2f,%.2f,%b,%s,%d,%.2f\n",
                        sd.getId(), sd.getName(), sd.getMaxSpeed(),
                        sd.getBatteryCapacity(), sd.getBatteryLevel(),
                        sd.isAvailable(), sd.getAssignedIncidentId(), sd.getCompletedIncidents(), sd.getTotalDistanceTravelled()));
            } else if (u instanceof FloodRescueBoat) {
                FloodRescueBoat frb = (FloodRescueBoat) u;
                uw.write(String.format("FLOOD_RESCUE_BOAT,%s,%s,%.2f,%.2f,%.2f,%.2f,%d,%d,%b,%s,%d,%.2f\n",
                        frb.getId(), frb.getName(), frb.getMaxSpeed(), frb.getTrafficFactor(),
                        frb.getFuelCapacity(), frb.getFuelLevel(), frb.getPatientCapacity(), frb.getCurrentPassengers(),
                        frb.isAvailable(), frb.getAssignedIncidentId(), frb.getCompletedIncidents(), frb.getTotalDistanceTravelled()));
            }
        }
        uw.close();

        BufferedWriter iw = new BufferedWriter(new FileWriter(prefix + "_incidents.csv"));
        for (int i = 0; i < incidentCount; i++) {
            Incident inc = incidents[i];
            String base = inc.getId() + "," + inc.getDescription() + "," +
                    inc.getDistanceFromBase() + "," + inc.getSeverity() + "," +
                    inc.getStatus() + "," + inc.getAssignedUnitId();
            if (inc instanceof MedicalIncident) {
                MedicalIncident mi = (MedicalIncident) inc;
                iw.write("MEDICAL," + base + "," + mi.getPatientCount() + "," + mi.getCriticalPatients() + "\n");
            } else if (inc instanceof FireIncident) {
                FireIncident fi = (FireIncident) inc;
                iw.write("FIRE," + base + "," + fi.getAffectedArea() + "," + fi.isHazardousMaterial() + "\n");
            } else if (inc instanceof InfrastructureIncident) {
                InfrastructureIncident ii = (InfrastructureIncident) inc;
                iw.write("INFRASTRUCTURE," + base + "," + ii.getAffectedUsers() + "," + ii.isCriticalService() + "\n");
            } else if (inc instanceof SearchIncident) {
                SearchIncident si = (SearchIncident) inc;
                iw.write("SEARCH," + base + "," + si.getMissingPersons() + "," + si.getSearchArea() + "\n");
            } else if (inc instanceof FloodIncident) {
                FloodIncident fli = (FloodIncident) inc;
                iw.write("FLOOD," + base + "," + fli.getAffectedResidents() + "," + fli.isRisingWater() + "\n");
            }
        }
        iw.close();
        System.out.println("State saved to " + prefix + "_units.csv and " + prefix + "_incidents.csv");
    }
    public void loadState(String prefix) throws Exception {
        units = new ResponseUnit[units.length];
        incidents = new Incident[incidents.length];
        unitCount = 0;
        incidentCount = 0;

        BufferedReader ur = new BufferedReader(new FileReader(prefix + "_units.csv"));
        String line;
        while ((line = ur.readLine()) != null) {
            if (line.trim().isEmpty()) continue;

            ResponseUnit unit = null;
            boolean available;
            String assignedIncidentId;
            int completedIncidents;
            double totalDistance;

            try {
                String[] p = line.split(",");
                String type = p[0];
                String id = p[1];
                String name = p[2];
                double maxSpeed = Double.parseDouble(p[3]);
                switch (type) {
                    case "AMBULANCE": {
                        double trafficFactor = Double.parseDouble(p[4]);
                        double fuelCap = Double.parseDouble(p[5]);
                        double fuelLevel = Double.parseDouble(p[6]);
                        int patientCap = Integer.parseInt(p[7]);
                        int currentPatients = Integer.parseInt(p[8]);
                        available = Boolean.parseBoolean(p[9]);
                        assignedIncidentId = p[10].equals("null") ? null : p[10];
                        completedIncidents = Integer.parseInt(p[11]);
                        totalDistance = Double.parseDouble(p[12]);

                        Ambulance amb = new Ambulance(id, name, maxSpeed, trafficFactor, fuelLevel);
                        if (currentPatients > 0) {
                            amb.boardPatients(currentPatients);
                        }
                        unit = amb;
                        break;
                    }

                    case "FIRE_ENGINE": {
                        double trafficFactor = Double.parseDouble(p[4]);
                        double fuelCap = Double.parseDouble(p[5]);
                        double fuelLevel = Double.parseDouble(p[6]);
                        double waterCap = Double.parseDouble(p[7]);
                        double waterLevel = Double.parseDouble(p[8]);
                        available = Boolean.parseBoolean(p[9]);
                        assignedIncidentId = p[10].equals("null") ? null : p[10];
                        completedIncidents = Integer.parseInt(p[11]);
                        totalDistance = Double.parseDouble(p[12]);

                        FireEngine fe = new FireEngine(id, name, maxSpeed, trafficFactor, fuelLevel, waterLevel);
                        unit = fe;
                        break;
                    }

                    case "REPAIR_VAN": {
                        double trafficFactor = Double.parseDouble(p[4]);
                        double fuelCap = Double.parseDouble(p[5]);
                        double fuelLevel = Double.parseDouble(p[6]);
                        int supplyCap = Integer.parseInt(p[7]);
                        int supplyLevel = Integer.parseInt(p[8]);
                        available = Boolean.parseBoolean(p[9]);
                        assignedIncidentId = p[10].equals("null") ? null : p[10];
                        completedIncidents = Integer.parseInt(p[11]);
                        totalDistance = Double.parseDouble(p[12]);

                        RepairVan rv = new RepairVan(id, name, maxSpeed, trafficFactor, fuelLevel, supplyLevel);
                        unit = rv;
                        break;
                    }

                    case "SEARCH_DRONE": {
                        double batteryCap = Double.parseDouble(p[4]);
                        double batteryLevel = Double.parseDouble(p[5]);
                        available = Boolean.parseBoolean(p[6]);
                        assignedIncidentId = p[7].equals("null") ? null : p[7];
                        completedIncidents = Integer.parseInt(p[8]);
                        totalDistance = Double.parseDouble(p[9]);

                        SearchDrone sd = new SearchDrone(id, name, maxSpeed, batteryLevel);
                        unit = sd;
                        break;
                    }

                    case "FLOOD_RESCUE_BOAT": {
                        double trafficFactor = Double.parseDouble(p[4]);
                        double fuelCap = Double.parseDouble(p[5]);
                        double fuelLevel = Double.parseDouble(p[6]);
                        int passengerCap = Integer.parseInt(p[7]);
                        int currentPassengers = Integer.parseInt(p[8]);
                        available = Boolean.parseBoolean(p[9]);
                        assignedIncidentId = p[10].equals("null") ? null : p[10];
                        completedIncidents = Integer.parseInt(p[11]);
                        totalDistance = Double.parseDouble(p[12]);

                        FloodRescueBoat frb = new FloodRescueBoat(id, name, maxSpeed, trafficFactor, fuelLevel);
                        if (currentPassengers > 0) {
                            frb.boardPatients(currentPassengers);
                        }
                        unit = frb;
                        break;
                    }

                    default:
                        throw new InvalidOperationException("Unknown unit type: " + type);
                }

                if (unit != null) {
                    if (!available && assignedIncidentId != null) {
                        unit.assignIncident(assignedIncidentId);
                    } else if (!available) {
                        System.out.println("Warning: unit " + unit.getId() +
                                " saved as unavailable with no assignment; restored as available.");
                    }
                    for (int k = 0; k < completedIncidents; k++) {
                        unit.incrementCompletedIncidents();
                    }
                    unit.setTotalDistanceTravelled(totalDistance);
                    addUnit(unit);
                }
            } catch (Exception e) {
                System.out.println("Skipping malformed unit record: " + line);
            }
        }
        ur.close();

        BufferedReader ir = new BufferedReader(new FileReader(prefix + "_incidents.csv"));
        while ((line = ir.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] p = line.split(",");
            String type = p[0];
            try {
                switch (type) {
                    case "MEDICAL":
                        MedicalIncident mi = new MedicalIncident(p[1], p[2], Double.parseDouble(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[7]), Integer.parseInt(p[8]));
                        mi.setStatus(p[5]);
                        mi.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                        addIncident(mi);
                        break;
                    case "FIRE":
                        FireIncident fi = new FireIncident(p[1], p[2], Double.parseDouble(p[3]),
                                Integer.parseInt(p[4]), Double.parseDouble(p[7]), Boolean.parseBoolean(p[8]));
                        fi.setStatus(p[5]);
                        fi.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                        addIncident(fi);
                        break;
                    case "INFRASTRUCTURE":
                        InfrastructureIncident ii = new InfrastructureIncident(p[1], p[2], Double.parseDouble(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[7]), Boolean.parseBoolean(p[8]));
                        ii.setStatus(p[5]);
                        ii.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                        addIncident(ii);
                        break;
                    case "SEARCH":
                        SearchIncident si = new SearchIncident(p[1], p[2], Double.parseDouble(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[7]), Double.parseDouble(p[8]));
                        si.setStatus(p[5]);
                        si.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                        addIncident(si);
                        break;
                    case "FLOOD":
                        FloodIncident fli = new FloodIncident(p[1], p[2], Double.parseDouble(p[3]),
                                Integer.parseInt(p[4]), Integer.parseInt(p[7]), Boolean.parseBoolean(p[8]));
                        fli.setStatus(p[5]);
                        fli.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                        addIncident(fli);
                        break;
                    default:
                        System.out.println("Unknown incident type: " + type);
                }
            } catch (Exception e) {
                System.out.println("Skipping malformed incident record: " + line);
            }
        }
        ir.close();
        System.out.println("State loaded from " + prefix + "_units.csv and " + prefix + "_incidents.csv");
    }
}
