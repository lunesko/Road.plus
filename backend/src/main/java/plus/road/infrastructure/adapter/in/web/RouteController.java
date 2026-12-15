package plus.road.infrastructure.adapter.in.web;

import org.springframework.web.bind.annotation.*;
import plus.road.domain.model.*;
import plus.road.domain.port.in.AnalyzeRoute;

@RestController
@RequestMapping("/api/v1/route")
public class RouteController {
    private final AnalyzeRoute useCase;
    public RouteController(AnalyzeRoute useCase) { this.useCase = useCase; }

    public record Request(GeoPoint start, GeoPoint end, FuelProfile profile,
                          double ambientTemp, double roughness) {}

    @PostMapping("/analyze")
    public RouteCalculationResult analyze(@RequestBody Request request) {
        return useCase.analyze(request.start(), request.end(), request.profile(),
                request.ambientTemp(), request.roughness());
    }
}
