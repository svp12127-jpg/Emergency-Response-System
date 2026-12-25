package units;

import capabilities.FuelPowered;
import capabilities.SupplyCarrier;
import dispatch.DispatchPolicy;
import exceptions.InsufficientResourceException;
import exceptions.InvalidOperationException;
import incidents.FireIncident;
import incidents.Incident;
import incidents.InfrastructureIncident;

public class RepairVan  extends GroundResponseUnit implements FuelPowered, SupplyCarrier {
    private double fuelCapacity=100;
    private double fuelEfficiency=10;
    private int supplyCapacity=30;
    private double fuelLevel;
    private int supplyLevel;

    public RepairVan(String id, String name, double maxSpeed, double trafficFactor, double fuelLevel,int supplyLevel) throws InvalidOperationException{
        super(id,name,maxSpeed,trafficFactor);
        if (fuelLevel < 0 || fuelLevel > fuelCapacity) {
            throw new InvalidOperationException("Invalid fuel level.");
        }

        if (supplyLevel < 0 || supplyLevel > supplyCapacity) {
            throw new InvalidOperationException("Invalid supply level.");
        }
        this.fuelLevel=fuelLevel;
        this.supplyLevel=supplyLevel;
    }

    @Override
    public double getFuelLevel(){
        return fuelLevel;
    }
    @Override
    public int getSupplyLevel(){
        return supplyLevel;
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
    public void loadSupplies(int number) throws InvalidOperationException{
        if(number<=0){
            throw new InvalidOperationException("Number of supplies should be positive");
        }
        if(supplyLevel+number>supplyCapacity){
            supplyLevel = supplyCapacity;
        }
        else{
            supplyLevel=supplyLevel+number;
        }
    }
    @Override
    public void useSupplies(int number) throws InvalidOperationException,InsufficientResourceException{
        if(number<=0){
            throw new InvalidOperationException("Number of supplies needs to positive");
        }
        if (supplyLevel - number<0){
            throw new InsufficientResourceException("Insufficient supplies.");
        }
        supplyLevel=supplyLevel-number;
    }

    @Override
    public int getSupplyCapacity(){
        return supplyCapacity;
    }
    @Override
    public String getCapability(){
        return "REPAIR";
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
        if (incident instanceof InfrastructureIncident) {
            boolean hasFuel = hasFuelFor(incident.getDistanceFromBase() * 2);
            boolean hasSupplies = supplyLevel >= incident.getWorkload();
            return hasFuel && hasSupplies;
        }
        return false;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        if(fuelLevel< policy.getLowFuelThreshold()*fuelCapacity){
            score += policy.getLowFuelPenalty();
        }
        if(supplyLevel<policy.getLowSupplyThreshold()*supplyCapacity){
            score += policy.getLowSupplyPenalty();
        }
        return score;
    }
    @Override
    public void performIncidentWork(Incident incident) {
        if (!(incident instanceof InfrastructureIncident)) {
            throw new InvalidOperationException(
                    "Repair van can only perform infrastructure incident work."
            );
        }

        useSupplies((int) incident.getWorkload());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Fuel: " + fuelLevel + "/" + fuelCapacity + "L | Supplies: " + supplyLevel + "/" + supplyCapacity);
    }
}
