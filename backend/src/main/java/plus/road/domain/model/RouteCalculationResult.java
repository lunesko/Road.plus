package plus.road.domain.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.List;
import java.util.Objects;

public record RouteCalculationResult(List<MicroSegment> segments, List<Double> elevationMeters,
        double distanceKm, double fuelLiters, BigDecimal fuelCost, Currency currency,
        boolean directEstimate) {
    public RouteCalculationResult {
        segments = List.copyOf(segments);
        elevationMeters = List.copyOf(elevationMeters);
        if (segments.isEmpty() || (!elevationMeters.isEmpty() && elevationMeters.size() != segments.size() + 1))
            throw new IllegalArgumentException("Invalid route profile");
        Measures.positive(distanceKm, "distanceKm");
        Measures.positive(fuelLiters, "fuelLiters");
        Objects.requireNonNull(currency);
        if (fuelCost == null || fuelCost.signum() < 0) throw new IllegalArgumentException("Invalid fuel cost");
    }
}
