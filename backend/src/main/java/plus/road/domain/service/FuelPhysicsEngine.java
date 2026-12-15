package plus.road.domain.service;

import plus.road.domain.model.*;

public final class FuelPhysicsEngine {
    public double estimateLiters(MicroSegment segment, FuelProfile profile, double ambientTemp,
                                 double calibratedMultiplier) {
        Measures.range(ambientTemp, -100, 70, "ambientTemp");
        Measures.positive(calibratedMultiplier, "calibratedMultiplier");
        double slope = segment.elevationDeltaMeters() / (segment.distanceKm() * 1000) * 100;
        double grade = slope >= 0 ? 1 + 0.045 * slope : Math.max(0.45, 1 - 0.018 * Math.abs(slope));
        double surface = 1 + 0.14 * segment.roughnessIndex();
        double temperature = 1 + Math.max(0, 5 - ambientTemp) * 0.004;
        return segment.distanceKm() / 100 * profile.litersPer100Km()
                * grade * surface * temperature * calibratedMultiplier;
    }

    public double calibrateSegmentMultiplier(double current, double predictedLiters, double actualLiters) {
        Measures.range(current, 0.75, 1.30, "current");
        Measures.positive(predictedLiters, "predictedLiters");
        Measures.positive(actualLiters, "actualLiters");
        double ratio = Math.clamp(actualLiters / predictedLiters, 0.75, 1.30);
        return Math.clamp(current * (0.8 + 0.2 * ratio), 0.75, 1.30);
    }
}
