package plus.road.domain.port.out;

import plus.road.domain.model.*;
public interface RoutingPort {
    RoutePath route(GeoPoint start, GeoPoint end);
}
