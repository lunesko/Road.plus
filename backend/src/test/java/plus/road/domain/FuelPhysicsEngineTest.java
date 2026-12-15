package plus.road.domain;

import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;
import plus.road.application.service.RouteAnalysisService;
import plus.road.domain.model.*;
import plus.road.domain.service.*;
import static org.assertj.core.api.Assertions.*;

class FuelPhysicsEngineTest {
    private final FuelPhysicsEngine engine = new FuelPhysicsEngine();
    private final GeoPoint a = new GeoPoint(50, 30), b = new GeoPoint(50, 30.1);
    private final FuelProfile profile = new FuelProfile(10, new BigDecimal("59.99"), Currency.getInstance("UAH"));

    @Test void uphillRoughColdSegment() {
        var segment = new MicroSegment(a, b, 1, 50, 1, null);
        assertThat(engine.estimateLiters(segment, profile, -5, 1))
                .isCloseTo(0.1 * 1.225 * 1.14 * 1.04, within(1e-10));
    }

    @Test void downhillFloorAndWarmBaseline() {
        assertThat(engine.estimateLiters(new MicroSegment(a,b,1,-400,0,null), profile, 5, 1))
                .isCloseTo(0.045, within(1e-10));
    }

    @Test void clampsDriverOutliers() {
        assertThat(engine.calibrateSegmentMultiplier(1, 10, 1000)).isCloseTo(1.06, within(1e-10));
        assertThat(engine.calibrateSegmentMultiplier(1, 10, 0.001)).isCloseTo(0.95, within(1e-10));
        assertThatThrownBy(() -> engine.calibrateSegmentMultiplier(1, 0, 5)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test void wrapsCompassAtNorth() {
        var matcher = new GeoBearingMatcher();
        assertThat(matcher.matches(350, 25)).isTrue();
        assertThat(matcher.matches(350, 26)).isFalse();
        assertThat(matcher.matches(360, 180)).isFalse();
    }

    @Test void removesDuplicateVerticesAndRoundsOnce() {
        var service = new RouteAnalysisService((from,to) -> new RoutePath(List.of(a,a,b),false),
                points -> List.of(120d,125d), engine);
        var result = service.analyze(a,b,profile,20,0);
        assertThat(result.segments()).hasSize(1);
        assertThat(result.segments().getFirst().elevationDeltaMeters()).isEqualTo(5);
        assertThat(result.fuelCost()).isEqualByComparingTo(BigDecimal.valueOf(result.fuelLiters())
                .multiply(profile.pricePerLiter()).setScale(2, java.math.RoundingMode.HALF_UP));
    }
}
