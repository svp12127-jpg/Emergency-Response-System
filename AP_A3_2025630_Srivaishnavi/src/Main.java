import java.util.Scanner;
import dispatch.DispatchManager;
import dispatch.DispatchPolicy;
import units.*;
import incidents.*;
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        DispatchManager manager = new DispatchManager(new DispatchPolicy());

        while(true){
            printMenu();
            System.out.println("Enter your choice: ");
            String input = scanner.nextLine();
            int choice;
            try {
                choice = Integer.parseInt(input.trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            switch (choice) {
                case 1:
                    try {
                        System.out.print("Enter unit type (AMBULANCE/FIRE ENGINE/REPAIR VAN/SEARCH DRONE/FLOOD RESCUE BOAT): ");
                        String unitType = scanner.nextLine().toUpperCase();
                        System.out.print("Enter ID: ");
                        String uid = scanner.nextLine();
                        System.out.print("Enter name: ");
                        String uname = scanner.nextLine();
                        System.out.print("Enter max speed: ");
                        double uspeed = Double.parseDouble(scanner.nextLine());

                        switch (unitType) {
                            case "AMBULANCE":
                                System.out.print("Enter traffic factor:");
                                double tfAMB = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter fuel level: ");
                                double flAMB = Double.parseDouble(scanner.nextLine());
                                Ambulance a = new Ambulance(uid, uname, uspeed, tfAMB, flAMB);
                                manager.addUnit(a);
                                System.out.println("Ambulance added successfully.");
                                break;

                            case "FIRE ENGINE":
                                System.out.print("Enter traffic factor:");
                                double tfFIRE = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter fuel level: ");
                                double flFIRE = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter water level: ");
                                double wlFIRE = Double.parseDouble(scanner.nextLine());
                                FireEngine f = new FireEngine(uid, uname, uspeed, tfFIRE, flFIRE, wlFIRE);
                                manager.addUnit(f);
                                System.out.println("Fire Engine added successfully.");
                                break;

                            case "REPAIR VAN":
                                System.out.print("Enter traffic factor:");
                                double tfVAN = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter fuel level: ");
                                double flVAN = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter supply level: ");
                                int slVAN = Integer.parseInt(scanner.nextLine());
                                RepairVan v = new RepairVan(uid, uname, uspeed, tfVAN, flVAN, slVAN);
                                manager.addUnit(v);
                                System.out.println("Repair Van added successfully.");
                                break;

                            case "SEARCH DRONE":
                                System.out.print("Enter battery level: ");
                                double bl = Double.parseDouble(scanner.nextLine());
                                SearchDrone sd = new SearchDrone(uid, uname, uspeed, bl);
                                manager.addUnit(sd);
                                System.out.println("Search Drone added successfully.");
                                break;
                            case "FLOOD RESCUE BOAT":
                                System.out.print("Enter traffic factor: ");
                                double tfFRB = Double.parseDouble(scanner.nextLine());
                                System.out.print("Enter fuel level: ");
                                double flFRB = Double.parseDouble(scanner.nextLine());
                                FloodRescueBoat frb = new FloodRescueBoat(uid, uname, uspeed, tfFRB, flFRB);
                                manager.addUnit(frb);
                                System.out.println("Flood Rescue Boat added successfully.");
                                break;
                            default:
                                System.out.println("Unknown unit type.");
                        }
                    }
                     catch (Exception e) {
                            System.out.println("Error: " + e.getMessage());
                        }
                    break;
                case 2:
                    try {
                        System.out.print("Enter unit ID to remove: ");
                        String removeId = scanner.nextLine();
                        manager.removeUnit(removeId);
                        System.out.println("Unit removed successfully.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 3:
                    try {
                        System.out.print("Enter incident type (MEDICAL/FIRE/INFRASTRUCTURE/SEARCH/FLOOD): ");
                        String incType = scanner.nextLine().toUpperCase();
                        System.out.print("Enter ID: ");
                        String iid = scanner.nextLine();
                        System.out.print("Enter description: ");
                        String idesc = scanner.nextLine();
                        System.out.print("Enter distance from base: ");
                        double idist = Double.parseDouble(scanner.nextLine());
                        System.out.print("Enter severity (1-5): ");
                        int isev = Integer.parseInt(scanner.nextLine());

                        switch (incType) {
                            case "MEDICAL":
                                System.out.print("Enter patient count: ");
                                int pc = Integer.parseInt(scanner.nextLine());
                                System.out.print("Enter critical patients: ");
                                int cp = Integer.parseInt(scanner.nextLine());
                                manager.addIncident(new MedicalIncident(iid, idesc, idist, isev, pc, cp));
                                System.out.println("Medical incident added.");
                                break;
                            case "FIRE":
                                System.out.print("Enter affected area: ");
                                double area = Double.parseDouble(scanner.nextLine());
                                boolean haz = readBoolean(scanner, "Hazardous material? (true/false): ");
                                manager.addIncident(new FireIncident(iid, idesc, idist, isev, area, haz));
                                System.out.println("Fire incident added.");
                                break;
                            case "INFRASTRUCTURE":
                                System.out.print("Enter affected users: ");
                                int au = Integer.parseInt(scanner.nextLine());
                                boolean cs = readBoolean(scanner, "Critical service? (true/false): ");
                                manager.addIncident(new InfrastructureIncident(iid, idesc, idist, isev, au, cs));
                                System.out.println("Infrastructure incident added.");
                                break;
                            case "SEARCH":
                                System.out.print("Enter missing persons: ");
                                int mp = Integer.parseInt(scanner.nextLine());
                                System.out.print("Enter search area: ");
                                double sa = Double.parseDouble(scanner.nextLine());
                                manager.addIncident(new SearchIncident(iid, idesc, idist, isev, mp, sa));
                                System.out.println("Search incident added.");
                                break;
                            case "FLOOD":
                                System.out.print("Enter affected residents: ");
                                int ar = Integer.parseInt(scanner.nextLine());
                                boolean rw = readBoolean(scanner, "Rising water? (true/false): ");
                                manager.addIncident(new FloodIncident(iid, idesc, idist, isev, ar, rw));
                                System.out.println("Flood incident added.");
                                break;
                            default:
                                System.out.println("Unknown incident type.");
                        }
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 4:
                    try {
                        System.out.print("Enter incident ID to remove: ");
                        String removeIncId = scanner.nextLine();
                        manager.removeIncident(removeIncId);
                        System.out.println("Incident removed successfully.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 5:
                    try {
                        System.out.print("Enter unit ID to find: ");
                        String findUnitId = scanner.nextLine();
                        ResponseUnit foundUnit = manager.findUnit(findUnitId);
                        foundUnit.displayInfo();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 6:
                    try {
                        System.out.print("Enter incident ID to find: ");
                        String findIncId = scanner.nextLine();
                        Incident foundInc = manager.findIncident(findIncId);
                        foundInc.displayInfo();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 7:
                    try {
                        manager.listAllUnits();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 8:
                    try {
                        manager.listAllIncidents();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 9:
                    try {
                        System.out.print("Enter incident ID to preview dispatch candidates: ");
                        String previewId = scanner.nextLine();
                        manager.displayDispatchCandidates(previewId);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 10:
                    try {
                        System.out.print("Enter incident ID to dispatch best unit: ");
                        String dispatchId = scanner.nextLine();
                        ResponseUnit dispatched = manager.dispatchBestUnit(dispatchId);
                        System.out.println("Dispatched unit: " + dispatched.getId());
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 11:
                    try {
                        System.out.print("Enter incident ID to resolve: ");
                        String resolveId = scanner.nextLine();
                        manager.resolveIncident(resolveId);
                        System.out.println("Incident resolved successfully.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 12:
                    try {
                        System.out.print("Enter fuel amount to add: ");
                        double fuelAmount = Double.parseDouble(scanner.nextLine());
                        manager.refuelAll(fuelAmount);
                        System.out.println("All fuel-powered units refuelled.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 13:
                    try {
                        System.out.print("Enter battery amount to add: ");
                        double batteryAmount = Double.parseDouble(scanner.nextLine());
                        manager.rechargeAll(batteryAmount);
                        System.out.println("All battery-powered units recharged.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 14:
                    try {
                        System.out.print("Enter water amount to add: ");
                        double waterAmount = Double.parseDouble(scanner.nextLine());
                        manager.refillAllWater(waterAmount);
                        System.out.println("All water carriers refilled.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 15:
                    try {
                        System.out.print("Enter supply amount to add: ");
                        int supplyAmount = Integer.parseInt(scanner.nextLine());
                        manager.restockAllSupplies(supplyAmount);
                        System.out.println("All supply carriers restocked.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 16:
                    try {
                        String report = manager.generateReport();
                        System.out.println(report);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 17:
                    try {
                        manager.displayUnserviceableIncidents();
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 18:
                    try {
                        System.out.print("Enter filename prefix: ");
                        String savePrefix = scanner.nextLine();
                        manager.saveState(savePrefix);
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 19:
                    try {
                        System.out.print("Enter filename prefix: ");
                        String loadPrefix = scanner.nextLine();
                        manager.loadState(loadPrefix);
                        System.out.println("State loaded successfully.");
                    } catch (Exception e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 20:
                    try {
                        ArrayList<ResponseUnit> available = manager.getAvailableUnits();
                        if(available.isEmpty()){
                            System.out.println("No available units.");
                        }
                        else{
                            for(ResponseUnit u:available){
                                u.displayInfo();
                            }
                        }
                    } catch (Exception e){
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 21:
                    try {
                        System.out.print("Enter status (OPEN/ASSIGNED/RESOLVED): ");
                        String status = scanner.nextLine();
                        ArrayList<Incident> inciStatus = manager.getIncidentsByStatus(status);
                        if(inciStatus.isEmpty()){
                            System.out.println("No incident with that status.");
                        }
                        else{
                            for(Incident i:inciStatus){
                                i.displayInfo();
                            }
                        }
                    } catch (Exception e){
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 22:
                    try {
                        ArrayList<ResponseUnit> sorted = manager.getUnitsSortedByDistance();
                        if(sorted.isEmpty()){
                            System.out.println("No units.");
                        }
                        else{
                            for(ResponseUnit u:sorted){
                                u.displayInfo();
                            }
                        }
                    } catch (Exception e){
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 23:
                    try {
                        ArrayList<Incident> sorted = manager.getIncidentsSortedByPriority();
                        if(sorted.isEmpty()){
                            System.out.println("No incidents.");
                        }
                        else{
                            for(Incident i:sorted){
                                i.displayInfo();
                            }
                        }
                    } catch (Exception e){
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 24:
                    try {
                        HashSet<String> distinctCap = manager.getDistinctCapabilities();
                        if(distinctCap.isEmpty()){
                            System.out.println("No capabilities found.");
                        }
                        else{
                            for(String cap:distinctCap){
                                System.out.println(cap);
                            }
                        }
                    } catch (Exception e){
                        System.out.println("Error: " + e.getMessage());
                    }
                    break;
                case 25:
                    System.out.println("Exit");
                    scanner.close();
                    return;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }
    static boolean readBoolean(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim().toLowerCase();
            if (input.equals("true") || input.equals("t") || input.equals("yes") || input.equals("y")) {
                return true;
            }
            if (input.equals("false") || input.equals("f") || input.equals("no") || input.equals("n")) {
                return false;
            }
            System.out.println("Invalid input. Please enter true or false.");
        }
    }
    static void printMenu(){
        System.out.println("================ EMERGENCY DISPATCH SYSTEM ================");
        System.out.println("1. Add Response Unit");
        System.out.println("2. Remove Response Unit");
        System.out.println("3. Report New Incident");
        System.out.println("4. Remove Incident");
        System.out.println("5. Find Response Unit");
        System.out.println("6. Find Incident");
        System.out.println("7. List All Response Units");
        System.out.println("8. List All Incidents");
        System.out.println("9. Preview Dispatch Candidates");
        System.out.println("10. Dispatch Best Unit");
        System.out.println("11. Resolve Incident");
        System.out.println("12. Refuel Fuel-Powered Units");
        System.out.println("13. Recharge Battery-Powered Units");
        System.out.println("14. Refill Water Carriers");
        System.out.println("15. Restock Supply Carriers");
        System.out.println("16. Generate System Report");
        System.out.println("17. Display Unserviceable Incidents");
        System.out.println("18. Save State");
        System.out.println("19. Load State");
        System.out.println("20. List available units");
        System.out.println("21. List incidents by status");
        System.out.println("22. Display units sorted by distance");
        System.out.println("23. Display incidents sorted by priority");
        System.out.println("24. Display distinct capabilities");
        System.out.println("25. Exit");
        System.out.println("===========================================================");
    }
}
