package incidents;

import exceptions.InvalidOperationException;

public class FloodIncident extends Incident{
    private int affectedResidents;
    private boolean risingWater;

    public FloodIncident (String id,String description,double distanceFromBase,int severity,int affectedResidents, boolean risingWater) throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);
        if (affectedResidents < 0) {
            throw new InvalidOperationException(
                    "Affected residents cannot be negative."
            );
        }
        this.affectedResidents = affectedResidents;
        this.risingWater = risingWater;
    }

    public int getAffectedResidents(){
        return affectedResidents;
    }

    public boolean isRisingWater() {
        return risingWater;
    }

    @Override
    public String getRequiredCapability() {
        return "FLOOD";
    }

    @Override
    public double getPriorityWeight() {
        double base = 6 * getSeverity();
        if (isRisingWater()) {
            return base + 20;
        }
        return base;
    }
    @Override
    public double getWorkload() {
        return affectedResidents;
    }

}
