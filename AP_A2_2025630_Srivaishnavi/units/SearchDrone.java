package units;

import capabilities.BatteryPowered;
import exceptions.InsufficientResourceException;
import exceptions.InvalidOperationException;
import dispatch.DispatchPolicy;
import incidents.Incident;
import incidents.SearchIncident;

public class SearchDrone extends ResponseUnit implements BatteryPowered {
    private double batteryCapacity=100;
    private double travelConsumption=0.6;
    private double batteryLevel;

    public SearchDrone(String id, String name, double maxSpeed,double batteryLevel) throws InvalidOperationException{
        super(id, name, maxSpeed);
        if (batteryLevel < 0 || batteryLevel > batteryCapacity) {
            throw new InvalidOperationException("Invalid battery level.");
        }
        this.batteryLevel=batteryLevel;
    }

    @Override
    public void recharge(double amount) throws InvalidOperationException{
        if (amount <= 0) {
            throw new InvalidOperationException("Recharge amount must be positive");
        }
        if (batteryLevel + amount > batteryCapacity) {
            batteryLevel = batteryCapacity;
        } else {
            batteryLevel += amount;
        }
    }
    @Override
    public double getBatteryLevel(){
        return batteryLevel;
    }
    @Override
    public double getBatteryCapacity(){
        return batteryCapacity;
    }
    @Override
    public double consumeBattery(double amount){
        if (amount < 0) {
            throw new InvalidOperationException("Battery consumption cannot be negative.");
        }
        if (batteryLevel < amount) {
            throw new InsufficientResourceException("Insufficient battery");
        }
        batteryLevel -= amount;
        return amount;
    }
    @Override
    public boolean hasBatteryFor(double amount){
        if (amount < 0) {
            return false;
        }
        if (batteryLevel >= amount) {
            return true;
        }
        return false;
    }

    @Override
    public String getCapability(){
        return "SEARCH";
    }

    @Override
    public double estimateArrivalTime(double distance) {
        return super.estimateArrivalTime(distance) * 0.85;
    }

    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        double batteryNeeded = distance * travelConsumption;
        if (batteryLevel < batteryNeeded) {
            throw new InsufficientResourceException("Insufficient battery");
        }
        batteryLevel -= batteryNeeded;
        super.move(distance);
    }

    @Override
    public boolean hasResourcesFor(Incident incident){
        double distance = incident.getDistanceFromBase();
        double totalBattery = (distance * travelConsumption) + incident.getWorkload() + (distance * travelConsumption);
        return hasBatteryFor(totalBattery);
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy){
        double score = super.calculateDispatchScore(incident, policy);
        if (batteryLevel < policy.getLowBatteryThreshold() * batteryCapacity) {
            score += policy.getLowBatteryPenalty();
        }
        return score;
    }
    @Override
    public void performIncidentWork(Incident incident) {
        if (!(incident instanceof SearchIncident)) {
            throw new InvalidOperationException(
                    "Search drone can only perform search incident work."
            );
        }

        consumeBattery(incident.getWorkload());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Battery: " + batteryLevel + "/" + batteryCapacity);
    }
}

