package units;
import capabilities.FuelPowered;
import capabilities.PatientCarrier;
import exceptions.InvalidOperationException;
import exceptions.InsufficientResourceException;
import incidents.Incident;
import incidents.MedicalIncident;
import dispatch.DispatchPolicy;

public class Ambulance extends GroundResponseUnit implements FuelPowered, PatientCarrier {
    private double fuelLevel;
    private double fuelCapacity = 80;
    private double fuelEfficiency = 12;
    private int patientCapacity = 4;
    private int currentPatients = 0;

    public Ambulance(String id, String name, double maxSpeed, double trafficFactor, double fuelLevel) throws InvalidOperationException {
        super(id, name, maxSpeed, trafficFactor);
        if (fuelLevel < 0 || fuelLevel > fuelCapacity) {
            throw new InvalidOperationException("Invalid fuel level.");
        }
        this.fuelLevel = fuelLevel;
    }

    public int getPatientCapacity() {
        return patientCapacity;
    }

    public int getCurrentPatients() {
        return currentPatients;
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
    public double consumeFuel(double distance) throws InsufficientResourceException,InvalidOperationException {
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
        if (currentPatients + number <= patientCapacity) {
            currentPatients += number;
        } else {
            throw new InvalidOperationException("Patient capacity exceeded");
        }
    }

    @Override
    public void releasePatients(int number) throws InvalidOperationException {
        if (number <= 0) {
            throw new InvalidOperationException("Number of patients should be positive");
        }
        if (currentPatients - number >= 0) {
            currentPatients -= number;
        } else {
            throw new InsufficientResourceException("Number of patients exceeded");
        }
    }

    @Override
    public String getCapability() {
        return "MEDICAL";
    }

    @Override
    public boolean hasResourcesFor(Incident incident) {
        if (incident instanceof MedicalIncident) {
            MedicalIncident mi = (MedicalIncident) incident;
            int availableSpace = patientCapacity - currentPatients;
            boolean hasSpace = availableSpace >= mi.getPatientCount();
            boolean hasFuel = hasFuelFor(incident.getDistanceFromBase() * 2);
            return hasSpace && hasFuel;
        }
        return false;
    }

    @Override
    public double calculateDispatchScore(Incident incident, DispatchPolicy policy) {
        double score = super.calculateDispatchScore(incident, policy);
        score += 3 * currentPatients;
        if (fuelLevel < policy.getLowFuelThreshold() * fuelCapacity) {
            score += policy.getLowFuelPenalty();
        }
        return score;
    }
    @Override
    public void performIncidentWork(Incident incident) {
        if (!(incident instanceof MedicalIncident)) {
            throw new InvalidOperationException(
                    "Ambulance can only perform medical incident work."
            );
        }

        MedicalIncident medicalIncident = (MedicalIncident) incident;

        boardPatients(medicalIncident.getPatientCount());
        releasePatients(medicalIncident.getPatientCount());
    }

    @Override
    public void displayInfo() {
        super.displayInfo();
        System.out.println("  Fuel: " + fuelLevel + "/" + fuelCapacity + "L | Patients: " + currentPatients + "/" + patientCapacity);
    }
}
