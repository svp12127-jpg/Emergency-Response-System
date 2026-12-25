package dispatch;

import units.ResponseUnit;
import java.util.Comparator;

public class UnitDistanceComparator implements  Comparator<ResponseUnit>{
    public int compare(ResponseUnit a, ResponseUnit b){
        int diff=Double.compare(b.getTotalDistanceTravelled(), a.getTotalDistanceTravelled());
        if (diff!=0) {
            return diff;
        }
        return a.getId().compareTo(b.getId());
    }
}
