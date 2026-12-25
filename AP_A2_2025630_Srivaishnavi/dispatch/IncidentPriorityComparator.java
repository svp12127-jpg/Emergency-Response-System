package dispatch;

import incidents.Incident;
import java.util.Comparator;

public class IncidentPriorityComparator implements Comparator<Incident>{
    public int compare(Incident a, Incident b){
        int diff=Double.compare(b.getPriorityWeight(), a.getPriorityWeight());
        if (diff!=0) {
            return diff;
        }
        int dist=Double.compare(a.getDistanceFromBase(),b.getDistanceFromBase());
        if(dist!=0){
            return dist;
        }
        return a.getId().compareTo(b.getId());
    }
}
