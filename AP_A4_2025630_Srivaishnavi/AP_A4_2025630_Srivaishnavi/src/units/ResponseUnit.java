package units;
import exceptions.InvalidOperationException;
import incidents.Incident;
import dispatch.DispatchPolicy;

public class ResponseUnit {

    private String id;
    private String name;
    private double maxSpeed;
    private double totalDistanceTravelled;
    private boolean available;
    private String assignedIncidentId;
    private int completedIncidents;

    public ResponseUnit(String id, String name, double maxSpeed) throws InvalidOperationException{
        if (id==null || id.isEmpty()){
            throw new InvalidOperationException("ID cannot be null or empty");
        }
        if (name==null || name.isEmpty()){
            throw new InvalidOperationException("Name cannot be null or empty");
        }
        if (maxSpeed<=0) {
            throw new InvalidOperationException("Max speed must be greater than zero");
        }
        this.id=id;
        this.name=name;
        this.maxSpeed=maxSpeed;
        this.totalDistanceTravelled=0;
        this.available=true;
        this.assignedIncidentId=null;
        this.completedIncidents=0;
    }
    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public double getTotalDistanceTravelled() {
        return totalDistanceTravelled;
    }

    public boolean isAvailable() {
        return available;
    }

    public String getAssignedIncidentId() {
        return assignedIncidentId;
    }

    public int getCompletedIncidents() {
        return completedIncidents;
    }

    public void move(double distance) throws InvalidOperationException{
        if(distance<0){
            throw new InvalidOperationException("Distance cannot be negative");
        }
        totalDistanceTravelled+=distance;
        System.out.println("Unit "+id+" travelling " + distance+" km.");
    }

    public double estimateArrivalTime(double distance){

        if (distance < 0) {
            throw new InvalidOperationException(
                    "Distance cannot be negative");
        }
        return (distance/maxSpeed);
    }

    public String getCapability(){return "GENERAL";}

    public boolean canHandle(Incident incident){
        if (incident == null) {
            return false;
        }
        String cap=getCapability();
        String requiredCap=incident.getRequiredCapability();
        if(cap.equals(requiredCap)){
            return true;
        }
        else if(requiredCap.equals("GENERAL")){
            return true;
        }
        return false;
    }

    public boolean hasResourcesFor(Incident incident){
        return true;
    }

    public void performIncidentWork(Incident incident) {
        // Generic response units have no special operational work.
    }

    public double calculateDispatchScore(Incident incident, DispatchPolicy policy){
        double distance=incident.getDistanceFromBase();
        double arrivalTime = estimateArrivalTime(distance) * 60;
        double weight= incident.getPriorityWeight();
        return arrivalTime-weight;
    }

    public void assignIncident(String incidentId) throws InvalidOperationException{
        if (available==false){
            throw new InvalidOperationException("Unit is already assigned to an incident");
        }
        if (incidentId == null || incidentId.isEmpty()) {
            throw new InvalidOperationException(
                    "Invalid incident ID."
            );
        }
        this.assignedIncidentId = incidentId;
        this.available = false;
    }

    public void releaseIncident(){
        assignedIncidentId=null;
        available=true;
    }

    public void incrementCompletedIncidents(){
        completedIncidents++;
    }

    public void displayInfo(){
        System.out.println("Unit: "+ id+" | Name: "+ name+" | Speed: "
                + maxSpeed+" | Available: "+ available+" | Assigned: "+ assignedIncidentId+
                " | Completed: "+ completedIncidents+" | Distance Travelled: "+ totalDistanceTravelled);
    }

    protected void addDistance(double distance) {
        totalDistanceTravelled += distance;
    }
    public void setTotalDistanceTravelled(double distance) {
        this.totalDistanceTravelled = distance;
    }

    public void setCompletedIncidents(int count) {
        this.completedIncidents = count;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
    public void setAssignedIncidentId(String incidentId) {
        this.assignedIncidentId = incidentId;
    }

    @Override
    public String toString() {
        return getId() + " - " + getName() + " [" + getClass().getSimpleName() + "] Available: " + isAvailable();
    }
}
