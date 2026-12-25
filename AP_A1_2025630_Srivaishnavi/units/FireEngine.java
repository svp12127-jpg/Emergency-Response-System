package units;
import capabilities.WaterCarrier;
import capabilities.FuelPowered;
import dispatch.DispatchPolicy;
import exceptions.InsufficientResourceException;
import exceptions.InvalidOperationException;
import incidents.Incident;
import incidents.FireIncident;

public class FireEngine extends GroundResponseUnit implements FuelPowered, WaterCarrier{
    private double fuelCapacity=150;
    private double fuelEfficiency=5;
    private double waterCapacity=3000;
    private double fuelLevel;
    private double waterLevel;

    public FireEngine(String id, String name, double maxSpeed, double trafficFactor, double fuelLevel, double waterLevel) throws InvalidOperationException{
        super(id,name,maxSpeed,trafficFactor);
        if (fuelLevel < 0 || fuelLevel > fuelCapacity) {
            throw new InvalidOperationException("Invalid fuel level.");
        }

        if (waterLevel < 0 || waterLevel > waterCapacity) {
            throw new InvalidOperationException("Invalid water level.");
        }
        this.fuelLevel=fuelLevel;
        this.waterLevel=waterLevel;
    }
    @Override
    public double getFuelLevel(){
        return fuelLevel;
    }
    @Override
    public double getWaterLevel(){
        return waterLevel;
    }
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (amount <= 0) {
            throw new InvalidOperationException("Refuel amount must be positive");
        }
        if (fuelLevel + amount > fuelCapacity) {
            fuelLevel = fuelCapacity;
        } else {
            fuelLevel += amount;
        }

    }

    @Override
    public double getFuelCapacity() {
        return fuelCapacity;
    }

    @Override
    public double consumeFuel(double distance) throws InsufficientResourceException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative.");
        }
        double fuelNeeded = distance / fuelEfficiency;
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientResourceException("Insufficient fuel");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }

    @Override
    public boolean hasFuelFor(double distance) {
        if (distance < 0) {
            return false;
        }
        double fuelNeeded = distance / fuelEfficiency;
        if (fuelLevel >= fuelNeeded) {
            return true;
        }
        return false;
    }

    @Override
    public void refillWater(double amount)throws InvalidOperationException{
        if(amount<=0){
            throw new InvalidOperationException("Amount should be positive");
        }
        if(waterLevel + amount>waterCapacity){
            waterLevel = waterCapacity;
        }
        else{
            waterLevel=waterLevel+amount;
        }

    }

    @Override
    public void useWater(double amount) throws InvalidOperationException,InsufficientResourceException{
        if(amount<=0){
            throw new InvalidOperationException("Amount needs to positive");
        }
        if (waterLevel - amount<0){
            throw new InsufficientResourceException("Insufficient water");
        }
        waterLevel=waterLevel-amount;
    }
    @Override
    public double getWaterCapacity(){
        return waterCapacity;
    }

    @Override
    public String getCapability(){
        return "FIRE";
    }
    @Override
    public void move(double distance) throws InvalidOperationException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        double fuelNeeded = distance / fuelEfficiency;
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientResourceException("Insufficient fuel");
        }
        fuelLevel -= fuelNeeded;
        super.move(distance);
    }
    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident instanceof FireIncident) {
            boolean hasFuel = hasFuelFor(incident.getDistanceFromBase() * 2);
            boolean hasWater = waterLevel >= incident.getWorkload();
            return hasFuel && hasWater;
        }
        return false;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if(fuelLevel< policy.getLowFuelThreshold()*fuelCapacity){
            score += policy.getLowFuelPenalty();
        }
        if(waterLevel<policy.getLowWaterThreshold()*waterCapacity){
            score += policy.getLowWaterPenalty();
        }
        return score;
    }
    @Override
    public void performIncidentWork(Incident incident) {
        if (!(incident instanceof FireIncident)) {
            throw new InvalidOperationException(
                    "Fire engine can only perform fire incident work."
            );
        }

        useWater(incident.getWorkload());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Fuel: " + fuelLevel + "/" + fuelCapacity + "L | Water: " + waterLevel + "/" + waterCapacity + "L");
    }
}
