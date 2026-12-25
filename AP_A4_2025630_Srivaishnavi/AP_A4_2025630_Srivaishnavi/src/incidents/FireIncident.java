package incidents;
import exceptions.InvalidOperationException;

public class FireIncident extends Incident {
    private double affectedArea;
    private boolean hazardousMaterial;

    public FireIncident(String id, String description, double distanceFromBase, int severity, double affectedArea, boolean hazardousMaterial ) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);
        if (affectedArea < 0) {
            throw new InvalidOperationException("Affected area cannot be negative.");
        }
        this.affectedArea = affectedArea;
        this.hazardousMaterial = hazardousMaterial;
    }

    public double getAffectedArea(){
        return affectedArea;
    }

    public boolean isHazardousMaterial() {
        return hazardousMaterial;
    }

    @Override
    public String getRequiredCapability() {
        return "FIRE";
    }

    @Override
    public double getPriorityWeight() {
        if (isHazardousMaterial()){
            return 7 * getSeverity()+15;
        }
        return 7*getSeverity();
    }
    @Override
    public double getWorkload() {
        return 300*getSeverity()+0.2*affectedArea;
    }
}
