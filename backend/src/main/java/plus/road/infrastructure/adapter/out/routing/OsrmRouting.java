package plus.road.infrastructure.adapter.out.routing;

import java.util.ArrayList;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import plus.road.domain.model.*;
import plus.road.domain.port.out.RoutingPort;

@Component
public class OsrmRouting implements RoutingPort {
    private final RestClient client;
    private final String url;

    public OsrmRouting(RestClient client, @Value("${road.routing-url}") String url) {
        this.client = client;
        this.url = url;
    }

    public RoutePath route(GeoPoint start, GeoPoint end) {
        String coordinates = start.longitude() + "," + start.latitude() + ";" + end.longitude() + "," + end.latitude();
        try {
            var json = client.get().uri(url + "/route/v1/driving/" + coordinates + "?overview=full&geometries=geojson")
                    .retrieve().body(JsonNode.class);
            var points = new ArrayList<GeoPoint>();
            if (json != null && "Ok".equals(json.path("code").asText())) {
                for (var pair : json.at("/routes/0/geometry/coordinates")) {
                    if (!pair.path(0).isNumber() || !pair.path(1).isNumber()) break;
                    points.add(new GeoPoint(pair.get(1).doubleValue(), pair.get(0).doubleValue()));
                }
                if (points.size() == json.at("/routes/0/geometry/coordinates").size() && points.size() >= 2)
                    return new RoutePath(points, false);
            }
        } catch (RestClientException | IllegalArgumentException ignored) {
            // A direct estimate is explicitly labelled by the use case and UI.
        }
        return new RoutePath(List.of(start, end), true);
    }
}
