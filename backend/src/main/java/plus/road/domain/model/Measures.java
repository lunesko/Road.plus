package plus.road.domain.model;

public final class Measures {
    private Measures() {}

    public static double range(double value, double min, double max, String field) {
        if (!Double.isFinite(value) || value < min || value > max)
            throw new IllegalArgumentException(field + " outside supported range");
        return value;
    }

    public static double positive(double value, String field) {
        if (!Double.isFinite(value) || value <= 0)
            throw new IllegalArgumentException(field + " must be finite and positive");
        return value;
    }
}
