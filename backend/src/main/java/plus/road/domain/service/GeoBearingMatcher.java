package plus.road.domain.service;

import plus.road.domain.model.Measures;

public final class GeoBearingMatcher {
    public boolean matches(double vehicleBearing, double objectBearing) {
        Measures.range(vehicleBearing, 0, 360, "vehicleBearing");
        Measures.range(objectBearing, 0, 360, "objectBearing");
        return Math.abs(Math.IEEEremainder(vehicleBearing - objectBearing, 360)) <= 35;
    }
}
