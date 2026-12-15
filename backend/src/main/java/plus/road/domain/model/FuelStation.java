package plus.road.domain.model;

import java.util.Objects;

public record FuelStation(String id, GeoPoint location, double bearingDegrees) {
    public FuelStation {
        if (id == null || id.isBlank()) throw new IllegalArgumentException("Missing station ID");
        Objects.requireNonNull(location);
        Measures.range(bearingDegrees, 0, 360, "bearingDegrees");
    }
}
