package plus.road.domain.model;

import java.util.List;

public record RoutePath(List<GeoPoint> points, boolean directEstimate) {
    public RoutePath {
        points = List.copyOf(points);
        if (points.size() < 2) throw new IllegalArgumentException("Two route points required");
    }
}
