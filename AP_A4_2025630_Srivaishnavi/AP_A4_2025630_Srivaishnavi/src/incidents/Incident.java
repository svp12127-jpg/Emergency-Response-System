package incidents;
import exceptions.InvalidOperationException;

public class Incident {
    private String id;
    private String description;
    private double distanceFromBase;
    private int severity;
    private String status;
    private String assignedUnitId;

    public Incident(String id,String description,double distanceFromBase,int severity) throws InvalidOperationException{
        if (id == null || id.isEmpty()) {
            throw new InvalidOperationException("ID cannot be null or empty");
        }
        if (description == null || description.isEmpty()) {
            throw new InvalidOperationException("Description cannot be null or empty");
        }
        if (severity < 1 || severity > 5) {
            throw new InvalidOperationException("Severity must be between 1 and 5");
        }
        this.id=id;
        this.description=description;
        if (distanceFromBase < 0) {
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        this.distanceFromBase = distanceFromBase;
        this.severity=severity;
        this.status="OPEN";
        this.assignedUnitId=null;
    }
    public String getId(){
        return id;
    }
    public String getDescription(){
        return description;
    }
    public double getDistanceFromBase(){
        return distanceFromBase;
    }
    public int getSeverity(){
        return severity;
    }
    public String getStatus(){
        return status;
    }
    public String getAssignedUnitId() {
        return assignedUnitId;
    }
    public String getRequiredCapability() {
        return "GENERAL";
    }
    public double getPriorityWeight(){
        return severity*5;
    }
    public double getWorkload(){
        return severity;
    }
    public void setStatus(String status) {
        if (status == null ||
                (!status.equals("OPEN")
                        && !status.equals("ASSIGNED")
                        && !status.equals("RESOLVED"))) {
            throw new InvalidOperationException("Invalid incident status.");
        }

        this.status = status;
    }
    public void assignUnit(String unitId) throws InvalidOperationException {
        if (status.equals("RESOLVED")) {
            throw new InvalidOperationException("A resolved incident cannot be reassigned");
        }
        if (!status.equals("OPEN")) {
            throw new InvalidOperationException("Only OPEN incidents can be assigned");
        }
        if (unitId == null || unitId.isEmpty()) {
            throw new InvalidOperationException(
                    "Invalid unit ID."
            );
        }
        this.assignedUnitId = unitId;
        this.status = "ASSIGNED";
    }

    public void resolve() throws InvalidOperationException{
        if (!status.equals("ASSIGNED")){
            throw new InvalidOperationException("Incident is not assigned");
        }
        status="RESOLVED";
    }

    public void displayInfo(){
        System.out.println("Incident: "+ id+" | Description: "+ description+" | Distance from base: "
                + distanceFromBase+" | Severity: "+ severity+" | Status: "+ status+
                " | Assigned Unit Id: "+ assignedUnitId);
    }

    public void setAssignedUnitId(String unitId) {
        this.assignedUnitId = unitId;
    }
    @Override
    public String toString() {
        return "Incident: " + id
                + " | Description: " + description
                + " | Distance from base: " + distanceFromBase
                + " | Severity: " + severity
                + " | Status: " + status
                + " | Assigned Unit Id: " + assignedUnitId;
    }
}
