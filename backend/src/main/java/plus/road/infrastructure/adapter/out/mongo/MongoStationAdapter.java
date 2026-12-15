package plus.road.infrastructure.adapter.out.mongo;

import java.util.List;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.query.*;
import org.springframework.stereotype.Component;
import plus.road.domain.model.*;
import plus.road.domain.port.out.StationPort;
import plus.road.domain.service.GeoBearingMatcher;

@Component
public record MongoStationAdapter(MongoTemplate mongo) implements StationPort {
    public List<FuelStation> nearby(GeoPoint point, double bearingDegrees) {
        Measures.range(bearingDegrees, 0, 360, "bearingDegrees");
        var origin = new GeoJsonPoint(point.longitude(), point.latitude());
        var query = Query.query(Criteria.where("location").nearSphere(origin).maxDistance(2000));
        var matcher = new GeoBearingMatcher();
        try (var stations = mongo.stream(query, StationDocument.class)) {
            return stations.filter(s -> matcher.matches(bearingDegrees, s.bearingDegrees())).limit(50)
                    .map(s -> new FuelStation(s.id(), new GeoPoint(s.location().getY(), s.location().getX()), s.bearingDegrees()))
                    .toList();
        }
    }
}
