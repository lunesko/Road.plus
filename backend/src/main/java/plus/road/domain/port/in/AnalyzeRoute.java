package plus.road.domain.port.in;

import plus.road.domain.model.*;
public interface AnalyzeRoute {
    RouteCalculationResult analyze(GeoPoint start, GeoPoint end, FuelProfile profile,
                                   double ambientTemp, double roughness);
}
