package plus.road.domain.port.out;

import java.util.List;
import plus.road.domain.model.GeoPoint;
public interface ElevationPort {
    /** Returns one height per point, or an empty list if the profile is unavailable. */
    List<Double> elevations(List<GeoPoint> points);
}
