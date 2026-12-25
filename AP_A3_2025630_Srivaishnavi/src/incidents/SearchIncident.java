package incidents;

import exceptions.InvalidOperationException;

public class SearchIncident extends Incident{
    private int missingPersons;
    private double searchArea;

    public SearchIncident(String id, String description, double distanceFromBase, int severity, int missingPersons, double searchArea )throws InvalidOperationException {
        super(id, description, distanceFromBase, severity);
        if (missingPersons < 0) {
            throw new InvalidOperationException("Missing persons cannot be negative.");
        }

        if (searchArea < 0) {
            throw new InvalidOperationException("Search area cannot be negative.");
        }
        this.missingPersons = missingPersons;
        this.searchArea = searchArea;
    }

    public int getMissingPersons(){
        return missingPersons;
    }

    public double getSearchArea(){
        return searchArea;
    }
    @Override
    public String getRequiredCapability() {
        return "SEARCH";
    }

    @Override
    public double getPriorityWeight() {
        return 4*getSeverity()+2*missingPersons;
    }
    @Override
    public double getWorkload() {
        return 1.5*searchArea;
    }
}
