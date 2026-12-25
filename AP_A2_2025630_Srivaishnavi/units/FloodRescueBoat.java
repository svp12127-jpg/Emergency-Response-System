package units;
import capabilities.FuelPowered;
import capabilities.PatientCarrier;
import dispatch.DispatchPolicy;
import exceptions.InsufficientResourceException;
import exceptions.InvalidOperationException;
import incidents.FloodIncident;
import incidents.Incident;

public class FloodRescueBoat extends GroundResponseUnit implements FuelPowered, PatientCarrier {
    private double fuelLevel;
    private double fuelCapacity = 60;
    private double fuelEfficiency = 8;
    private int passengerCapacity = 6;
    private int currentPassengers = 0;

    public FloodRescueBoat(String id, String name, double maxSpeed, double trafficFactor, double fuelLevel) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor);
        if (fuelLevel < 0 || fuelLevel > fuelCapacity) {
            throw new InvalidOperationException("Invalid fuel level.");
        }

        this.fuelLevel = fuelLevel;
    }

    public int getCurrentPassengers() {
        return currentPassengers;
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
    public double getFuelLevel() {
        return fuelLevel;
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
    public void boardPatients(int number) throws InvalidOperationException {
        if (number <= 0) {
            throw new InvalidOperationException("Number of patients should be positive");
        }
        if (currentPassengers + number <= passengerCapacity) {
            currentPassengers += number;
        } else {
            throw new InvalidOperationException("Patient capacity exceeded");
        }
    }

    @Override
    public void releasePatients(int number) throws InvalidOperationException {
        if (number <= 0) {
            throw new InvalidOperationException("Number of patients should be positive");
        }
        if (currentPassengers - number >= 0) {
            currentPassengers -= number;
        } else {
            throw new InsufficientResourceException("Number of patients exceeded");
        }
    }

    @Override
    public String getCapability() {
        return "FLOOD";
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident instanceof FloodIncident) {
            int availableSpace = passengerCapacity - currentPassengers;
            boolean hasSpace = availableSpace >= (int) incident.getWorkload();
            boolean hasFuel = hasFuelFor(incident.getDistanceFromBase() * 2);
            return hasSpace && hasFuel;
        }
        return false;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        score += 3 * currentPassengers;
        if (fuelLevel < policy.getLowFuelThreshold() * fuelCapacity) {
            score += policy.getLowFuelPenalty();
        }
        return score;
    }

    @Override
    public int getPatientCapacity() {
        return passengerCapacity;
    }

    @Override
    public int getCurrentPatients() {
        return currentPassengers;
    }

    @Override
    public void performIncidentWork(Incident incident) {
        if (!(incident instanceof FloodIncident)) {
            throw new InvalidOperationException(
                    "Flood rescue boat can only perform flood incident work."
            );
        }

        FloodIncident floodIncident = (FloodIncident) incident;

        boardPatients(floodIncident.getAffectedResidents());
        releasePatients(floodIncident.getAffectedResidents());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Fuel: " + fuelLevel + "/" + fuelCapacity + "L | Passengers: " + currentPassengers + "/" + passengerCapacity);
    }
}
