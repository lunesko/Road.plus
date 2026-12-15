package plus.road.domain.model;

import java.math.BigDecimal;
import java.util.Currency;
import java.util.Objects;

public record FuelProfile(double litersPer100Km, BigDecimal pricePerLiter, Currency currency) {
    public FuelProfile {
        Measures.positive(litersPer100Km, "litersPer100Km");
        Objects.requireNonNull(currency);
        if (pricePerLiter == null || pricePerLiter.signum() < 0)
            throw new IllegalArgumentException("pricePerLiter must be non-negative");
    }
}
