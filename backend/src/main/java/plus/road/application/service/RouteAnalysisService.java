package plus.road.application.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import plus.road.domain.model.*;
import plus.road.domain.port.in.AnalyzeRoute;
import plus.road.domain.port.out.*;
import plus.road.domain.service.FuelPhysicsEngine;

public record RouteAnalysisService(RoutingPort routing, ElevationPort elevation, FuelPhysicsEngine engine)
        implements AnalyzeRoute {
    public RouteCalculationResult analyze(GeoPoint start, GeoPoint end, FuelProfile profile,
                                         double ambientTemp, double roughness) {
        if (start == null || end == null || profile == null || start.distanceKm(end) < 0.001)
            throw new IllegalArgumentException("Distinct endpoints at least one meter apart and a fuel profile are required");
        Measures.range(ambientTemp, -100, 70, "ambientTemp");
        Measures.range(roughness, 0, 1, "roughness");
        RoutePath path = routing.route(start, end);
        var points = new ArrayList<GeoPoint>();
        for (GeoPoint point : path.points()) {
            if (points.isEmpty() || points.getLast().distanceKm(point) > 0.000001) points.add(point);
        }
        if (points.size() < 2) throw new IllegalArgumentException("Route has no measurable segments");
        List<Double> heights = path.directEstimate() ? List.of() : elevation.elevations(points);
        var segments = new ArrayList<MicroSegment>();
        double distance = 0, liters = 0;
        for (int i = 1; i < points.size(); i++) {
            var a = points.get(i - 1);
            var b = points.get(i);
            double delta = heights.isEmpty() ? 0 : heights.get(i) - heights.get(i - 1);
            var segment = new MicroSegment(a, b, a.distanceKm(b), delta, roughness, null);
            segments.add(segment);
            distance += segment.distanceKm();
            liters += engine.estimateLiters(segment, profile, ambientTemp, 1);
        }
        var cost = profile.pricePerLiter().multiply(BigDecimal.valueOf(liters))
                .setScale(Math.max(0, profile.currency().getDefaultFractionDigits()), RoundingMode.HALF_UP);
        return new RouteCalculationResult(segments, heights, distance, liters, cost, profile.currency(), path.directEstimate());
    }
}
