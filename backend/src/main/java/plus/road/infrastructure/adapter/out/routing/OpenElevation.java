package plus.road.infrastructure.adapter.out.routing;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import plus.road.domain.model.GeoPoint;
import plus.road.domain.port.out.ElevationPort;

@Component
public class OpenElevation implements ElevationPort {
    private final RestClient client;
    private final String url;

    public OpenElevation(RestClient client, @Value("${road.elevation-url}") String url) {
        this.client = client;
        this.url = url;
    }

    public List<Double> elevations(List<GeoPoint> points) {
        if (url.isBlank() || points.size() > 1000) return List.of();
        try {
            var body = client.post().uri(url).body(Map.of("locations", points)).retrieve().body(JsonNode.class);
            if (body == null || body.path("results").size() != points.size()) return List.of();
            var heights = new ArrayList<Double>();
            for (var result : body.path("results")) {
                var height = result.path("elevation");
                if (!height.isNumber() || !Double.isFinite(height.doubleValue())
                        || Math.abs(height.doubleValue()) > 10000) return List.of();
                heights.add(height.doubleValue());
            }
            return heights;
        } catch (RestClientException ignored) {
            return List.of();
        }
    }
}
