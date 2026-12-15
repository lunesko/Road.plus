package plus.road.domain.model;

import java.util.Objects;

public record MicroSegment(GeoPoint start, GeoPoint end, double distanceKm,
                           double elevationDeltaMeters, double roughnessIndex, Long osmWayId) {
    public MicroSegment {
        Objects.requireNonNull(start);
        Objects.requireNonNull(end);
        Measures.positive(distanceKm, "distanceKm");
        Measures.range(elevationDeltaMeters, -20000, 20000, "elevationDeltaMeters");
        Measures.range(roughnessIndex, 0, 1, "roughnessIndex");
        if (osmWayId != null && osmWayId <= 0) throw new IllegalArgumentException("Invalid OSM way ID");
    }

    public double bearingDegrees() { return start.bearingTo(end); }
}
