package incidents;

import exceptions.InvalidOperationException;

public class MedicalIncident extends Incident {
    private int patientCount;
    private int criticalPatients;

    public MedicalIncident(String id, String description, double distanceFromBase, int severity, int patientCount, int criticalPatients) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);
        this.patientCount = patientCount;
        this.criticalPatients = criticalPatients;
        if (patientCount < 0) {
            throw new InvalidOperationException("Patient count cannot be negative.");
        }
        if (criticalPatients < 0) {
            throw new InvalidOperationException("Critical patient count cannot be negative.");
        }
        if (criticalPatients > patientCount) {
            throw new InvalidOperationException(
                    "Critical patients cannot exceed total patients."
            );
        }
    }

    public int getPatientCount() {
        return patientCount;
    }

    public int getCriticalPatients() {
        return criticalPatients;
    }

    @Override
    public String getRequiredCapability() {
        return "MEDICAL";
    }

    @Override
    public double getPriorityWeight() {
        return 6 * getSeverity() + 3 * criticalPatients;
    }

    @Override
    public double getWorkload() {
        return patientCount;
    }
}
