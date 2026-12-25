package dispatch;

import capabilities.*;
import exceptions.InvalidOperationException;
import exceptions.DuplicateIdException;
import exceptions.NoSuitableUnitException;
import incidents.*;
import units.*;
import java.io.*;
import java.util.*;

public class DispatchManager {
    private HashMap<String, ResponseUnit> units;
    private HashMap<String, Incident> incidents;
    private DispatchPolicy policy;

    public DispatchManager(DispatchPolicy policy){
        this.units= new HashMap<>();
        this.incidents=new HashMap<>();
        this.policy=policy;
    }
    public synchronized void addUnit(ResponseUnit unit) throws InvalidOperationException, DuplicateIdException{
        if(unit==null){
            throw new InvalidOperationException("Unit cannot be null");
        }
        if (units.containsKey(unit.getId())) {
            throw new DuplicateIdException("Unit ID already exists: "+ unit.getId());
        }
        units.put(unit.getId(),unit);
    }

    public synchronized void addIncident(Incident incident)throws InvalidOperationException, DuplicateIdException{
        if(incident==null){
            throw new InvalidOperationException("Incident cannot be null");
        }
        if (incidents.containsKey(incident.getId())) {
            throw new DuplicateIdException("Incident ID already exists: "+ incident.getId());
        }
        incidents.put(incident.getId(),incident);
    }

    public synchronized ResponseUnit findUnit(String id) throws InvalidOperationException{
        ResponseUnit u = units.get(id);
        if (u != null) return u;
        throw new InvalidOperationException("Response unit not found: " + id);
    }
    public synchronized Incident findIncident(String id) throws InvalidOperationException{
        Incident i=incidents.get(id);
        if(i!=null) return i;
        throw new InvalidOperationException("Incident not found: " + id);
    }

    public synchronized void removeUnit(String id) throws InvalidOperationException{
        ResponseUnit find=findUnit(id);
        if (!find.isAvailable()) {
            throw new InvalidOperationException("Cannot remove a unit that is currently assigned");
        }
        units.remove(id);
    }

    public synchronized void removeIncident(String id) throws InvalidOperationException{
        Incident find=findIncident(id);
        if (find.getStatus().equals("ASSIGNED")) {
            throw new InvalidOperationException("Cannot remove an incident that is currently assigned");
        }
        incidents.remove(id);
    }

    public synchronized ResponseUnit dispatchBestUnit(String incidentId) throws InvalidOperationException,NoSuitableUnitException{
        Incident incident = findIncident(incidentId);
        if (!incident.getStatus().equals("OPEN")) {
            throw new InvalidOperationException("Incident is not open");
        }
        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for(ResponseUnit unit : units.values()){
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
    public synchronized void displayDispatchCandidates(String incidentId) throws InvalidOperationException{
        Incident incident = findIncident(incidentId);
        System.out.println("Incident: " + incident.getId());
        System.out.println("Description: " + incident.getDescription());
        System.out.println("Severity: " + incident.getSeverity());
        ResponseUnit bestUnit = null;
        double bestScore = Double.MAX_VALUE;

        for (ResponseUnit unit : units.values()) {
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

    public synchronized void resolveIncident(String incidentId) throws InvalidOperationException {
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
        if (unit.isAvailable()
                || !incidentId.equals(unit.getAssignedIncidentId())) {
            throw new InvalidOperationException(
                    "The assigned response unit does not match this incident."
            );
        }

        unit.performIncidentWork(incident);
        unit.move(incident.getDistanceFromBase());
        unit.releaseIncident();
        unit.incrementCompletedIncidents();
        incident.resolve();
    }

    public synchronized void refuelAll(double amount) throws InvalidOperationException {
        for (ResponseUnit u : units.values()) {
            if (u instanceof FuelPowered) {
                ((FuelPowered) u).refuel(amount);
            }
        }
    }

    public synchronized void rechargeAll(double amount) throws InvalidOperationException{
        for (ResponseUnit u : units.values()) {
            if (u instanceof BatteryPowered) {
                ((BatteryPowered) u).recharge(amount);
            }
        }
    }

    public synchronized void refillAllWater(double amount)throws InvalidOperationException{
        for (ResponseUnit u : units.values()) {
            if (u instanceof WaterCarrier) {
                ((WaterCarrier) u).refillWater(amount);
            }
        }
    }

    public synchronized void restockAllSupplies(int amount)throws InvalidOperationException{
        for (ResponseUnit u : units.values()) {
            if (u instanceof SupplyCarrier) {
                ((SupplyCarrier) u).loadSupplies(amount);
            }
        }
    }
    private boolean isServiceable(Incident incident) {
        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable() &&
                    unit.canHandle(incident) &&
                    unit.hasResourcesFor(incident)) {
                return true;
            }
        }
        return false;
    }
    public synchronized String generateReport() {
        StringBuilder report = new StringBuilder();
        int available = 0, busy = 0;
        int open = 0, assigned = 0, resolved = 0;
        int highSeverityUnresolved = 0;
        double totalDistance = 0;
        int totalCompleted = 0;
        int unserviceableCount = 0;
        ResponseUnit busiestUnit = null;
        ResponseUnit farthestUnit=null;
        String farthestId = "None";

        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable()) available++;
            else busy++;
            totalDistance += unit.getTotalDistanceTravelled();
            totalCompleted += unit.getCompletedIncidents();
            if (busiestUnit == null ||
                    unit.getCompletedIncidents() > busiestUnit.getCompletedIncidents()) {
                busiestUnit = unit;
            }
            if(farthestUnit==null || unit.getTotalDistanceTravelled()>farthestUnit.getTotalDistanceTravelled()){
                farthestUnit=unit;
                farthestId=unit.getId();
            }
        }
        report.append("Total response units: "+ units.size()+"\n");
        report.append("Available units: "+available+"\n");
        report.append("Busy units: "+busy+"\n");
        report.append("Total distance travelled: "+totalDistance+"\n");
        report.append("Total completed incidents: "+totalCompleted+"\n");
        report.append("Total incidents: " + incidents.size() + "\n");
        for (Incident incident : incidents.values()) {
            if (incident.getStatus().equals("OPEN")) {
                open++;
                if (!isServiceable(incident)) {
                    unserviceableCount++;
                }
            } else if (incident.getStatus().equals("ASSIGNED")) {
                assigned++;
            } else if (incident.getStatus().equals("RESOLVED")) {
                resolved++;
            }
            if (!incident.getStatus().equals("RESOLVED") && incident.getSeverity() >= 4) {
                highSeverityUnresolved++;
            }
        }
        Incident highestPriority = null;
        for (Incident incident : incidents.values()) {
            if (incident.getStatus().equals("OPEN")) {
                if (highestPriority == null ||
                        incident.getPriorityWeight() > highestPriority.getPriorityWeight()) {
                    highestPriority = incident;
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
        report.append("Response unit with greatest distance travelled: "+farthestId+"\n");
        HashSet<String> caps = getDistinctCapabilities();
        report.append("Distinct capabilities:\n");
        for(String cap : caps){
            report.append("- "+cap+"\n");
        }
        return report.toString();
    }

    public synchronized void displayUnserviceableIncidents(){
        System.out.println("Currently Unserviceable Incidents");
        boolean unserviceable = false;
        for (Incident incident : incidents.values()) {
            if (incident.getStatus().equals("OPEN") && !isServiceable(incident)) {
                System.out.println(incident.getId() + " " +
                        incident.getRequiredCapability() + " No suitable available unit");
                unserviceable = true;
            }
        }
        if (!unserviceable) {
            System.out.println("All open incidents are currently serviceable");
        }
    }

    public synchronized void listAllUnits() {
        if (units.isEmpty()) {
            System.out.println("No units in system.");
            return;
        }
        for (ResponseUnit unit : units.values()) {
            unit.displayInfo();
        }
    }

    public synchronized void listAllIncidents() {
        if (incidents.isEmpty()) {
            System.out.println("No incidents in system.");
            return;
        }
        for (Incident incident : incidents.values()) {
            incident.displayInfo();
        }
    }
    private void requireFieldCount(String[] fields, int expected)
            throws IOException {
        if (fields.length != expected) {
            throw new IOException("Expected " + expected + " fields, found " + fields.length
            );
        }
    }

    private boolean parseBooleanStrict(String value) throws IOException {
        if (!"true".equalsIgnoreCase(value)
                && !"false".equalsIgnoreCase(value)) {
            throw new IOException("Invalid boolean value: " + value);
        }

        return Boolean.parseBoolean(value);
    }

    public synchronized void saveState(String prefix) throws IOException {
        BufferedWriter uw = new BufferedWriter(new FileWriter(prefix + "_units.csv"));
        for (ResponseUnit u : units.values()) {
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
        for (Incident inc : incidents.values()) {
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
    public synchronized void loadState(String prefix) throws Exception {
        HashMap<String, ResponseUnit> oldUnits = new HashMap<>(units);
        HashMap<String, Incident> oldIncidents = new HashMap<>(incidents);

        try {
            units.clear();
            incidents.clear();
            String line;
            try(BufferedReader ur = new BufferedReader(new FileReader(prefix + "_units.csv"))){
                while ((line = ur.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;

                    ResponseUnit unit = null;
                    boolean available;
                    String assignedIncidentId;
                    int completedIncidents;
                    double totalDistance;

                    try {
                        String[] p = line.split(",");
                        switch (p[0]) {
                            case "AMBULANCE":
                            case "FIRE_ENGINE":
                            case "REPAIR_VAN":
                            case "FLOOD_RESCUE_BOAT":
                                requireFieldCount(p, 13);
                                break;

                            case "SEARCH_DRONE":
                                requireFieldCount(p, 10);
                                break;

                            default:
                                throw new IOException("Unknown unit type: " + p[0]);
                        }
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
                                available = parseBooleanStrict(p[9]);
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
                                available = parseBooleanStrict(p[9]);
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
                                available = parseBooleanStrict(p[9]);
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
                                available = parseBooleanStrict(p[6]);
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
                                available = parseBooleanStrict(p[9]);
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
                                throw new IOException(
                                        "Unavailable unit has no assigned incident: " + unit.getId()
                                );
                            }
                            for (int k = 0; k < completedIncidents; k++) {
                                unit.incrementCompletedIncidents();
                            }
                            unit.setTotalDistanceTravelled(totalDistance);
                            addUnit(unit);
                        }
                    } catch (Exception e) {
                        throw new IOException("Malformed unit record: " + line, e);
                    }
                }
            }

            try(BufferedReader ir = new BufferedReader(new FileReader(prefix + "_incidents.csv"))) {
                while ((line = ir.readLine()) != null) {
                    if (line.trim().isEmpty()) continue;
                    String[] p = line.split(",");
                    requireFieldCount(p, 9);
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
                                        Integer.parseInt(p[4]), Double.parseDouble(p[7]), parseBooleanStrict(p[8]));
                                fi.setStatus(p[5]);
                                fi.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                                addIncident(fi);
                                break;
                            case "INFRASTRUCTURE":
                                InfrastructureIncident ii = new InfrastructureIncident(p[1], p[2], Double.parseDouble(p[3]),
                                        Integer.parseInt(p[4]), Integer.parseInt(p[7]), parseBooleanStrict(p[8]));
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
                                        Integer.parseInt(p[4]), Integer.parseInt(p[7]), parseBooleanStrict(p[8]));
                                fli.setStatus(p[5]);
                                fli.setAssignedUnitId(p[6].equals("null") ? null : p[6]);
                                addIncident(fli);
                                break;
                            default:
                                throw new IOException("Unknown incident type: " + type);
                        }
                    } catch (Exception e) {
                        throw new IOException("Malformed incident record: " + line, e);
                    }
                }
            }
            System.out.println("State loaded from " + prefix + "_units.csv and " + prefix + "_incidents.csv");

        } catch (Exception e) {
            units.clear();
            units.putAll(oldUnits);
            incidents.clear();
            incidents.putAll(oldIncidents);

            throw e;
        }
    }

    public synchronized ArrayList<ResponseUnit> getAvailableUnits(){
        ArrayList<ResponseUnit> result=new ArrayList<>();
        for (ResponseUnit unit : units.values()) {
            if (unit.isAvailable()) {
                result.add(unit);
            }
        }
        return result;
    }

    public synchronized ArrayList<ResponseUnit> getAllUnits() {
        return new ArrayList<>(units.values());
    }

    public synchronized ArrayList<Incident> getIncidentsByStatus(String status){
        ArrayList<Incident> ans= new ArrayList<>();
        for(Incident incident : incidents.values()){
            if(incident.getStatus().equals(status)){
                ans.add(incident);
            }
        }
        return ans;
    }

    public synchronized HashSet<String> getDistinctCapabilities(){
        HashSet<String> capabilities=new HashSet<>();
        for (ResponseUnit unit : units.values()) {
            capabilities.add(unit.getCapability());
        }
        return capabilities;
    }

    public synchronized ArrayList<ResponseUnit> getUnitsSortedByDistance(){
        ArrayList<ResponseUnit> sorted=new ArrayList<>(units.values());
        Collections.sort(sorted,new UnitDistanceComparator());
        return sorted;
    }

    public synchronized ArrayList<Incident> getIncidentsSortedByPriority(){
        ArrayList<Incident> sorted=new ArrayList<>(incidents.values());
        Collections.sort(sorted,new IncidentPriorityComparator());
        return sorted;
    }

    public synchronized void refillUnit(String unitId) throws InvalidOperationException {
        ResponseUnit unit = findUnit(unitId);

        if (unit instanceof FuelPowered) {
            FuelPowered fuelUnit = (FuelPowered) unit;
            double missingFuel = fuelUnit.getFuelCapacity() - fuelUnit.getFuelLevel();

            if (missingFuel > 0) {
                fuelUnit.refuel(missingFuel);
            }
        }

        if (unit instanceof WaterCarrier) {
            WaterCarrier waterUnit = (WaterCarrier) unit;
            double missingWater = waterUnit.getWaterCapacity() - waterUnit.getWaterLevel();

            if (missingWater > 0) {
                waterUnit.refillWater(missingWater);
            }
        }

        if (unit instanceof SupplyCarrier) {
            SupplyCarrier supplyUnit = (SupplyCarrier) unit;
            int missingSupplies = supplyUnit.getSupplyCapacity() - supplyUnit.getSupplyLevel();

            if (missingSupplies > 0) {
                supplyUnit.loadSupplies(missingSupplies);
            }
        }

        if (unit instanceof BatteryPowered) {
            BatteryPowered batteryUnit = (BatteryPowered) unit;
            double missingBattery = batteryUnit.getBatteryCapacity() - batteryUnit.getBatteryLevel();

            if (missingBattery > 0) {
                batteryUnit.recharge(missingBattery);
            }
        }
    }
}
