package plus.road.domain.port.out;

import java.util.List;
import plus.road.domain.model.*;
public interface StationPort {
    List<FuelStation> nearby(GeoPoint point, double bearingDegrees);
}
