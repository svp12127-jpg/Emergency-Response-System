package units;
import exceptions.InvalidOperationException;
public class GroundResponseUnit extends ResponseUnit{
    private double trafficFactor;
    public GroundResponseUnit(String id, String name, double maxSpeed, double trafficFactor) throws InvalidOperationException {
        super(id, name, maxSpeed);
        if (trafficFactor < 1.0) {
            throw new InvalidOperationException("Traffic factor must be >= 1.0");
        }
        this.trafficFactor = trafficFactor;
    }
    @Override
    public double estimateArrivalTime(double distance) {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        return (distance / getMaxSpeed()) * trafficFactor;
    }
    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        addDistance(distance);
        System.out.println("Unit " + getId() + " travelling by road for " + distance + " km.");
    }

    public double getTrafficFactor() {
        return trafficFactor;
    }
}
