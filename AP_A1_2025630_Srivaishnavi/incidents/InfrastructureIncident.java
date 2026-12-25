package incidents;
import exceptions.InvalidOperationException;

public class InfrastructureIncident extends Incident {
    private int affectedUsers;
    private boolean criticalService;

    public InfrastructureIncident(String id, String description, double distanceFromBase, int severity, int affectedUsers, boolean criticalService )throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);
        if (affectedUsers < 0) {
            throw new InvalidOperationException("Affected users cannot be negative.");
        }
        this.affectedUsers = affectedUsers;
        this.criticalService = criticalService;
    }

    public int getAffectedUsers(){
        return affectedUsers;
    }

    public boolean isCriticalService() {
        return criticalService;
    }
    @Override
    public String getRequiredCapability() {
        return "REPAIR";
    }

    @Override
    public double getPriorityWeight() {
        double userComponent = Math.min(affectedUsers / 100.0, 10);
        if (isCriticalService()){
            return 5* getSeverity()+10+userComponent;
        }
        return 5*getSeverity()+userComponent;
    }
    @Override
    public double getWorkload() {
        return Math.ceil(getSeverity()+affectedUsers/500.0);
    }
}
