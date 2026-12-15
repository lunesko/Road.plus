package plus.road.infrastructure.adapter.in.web;

import java.util.List;
import org.springframework.web.bind.annotation.*;
import plus.road.domain.model.*;
import plus.road.domain.port.out.StationPort;

@RestController
public record StationController(StationPort stations) {
    @GetMapping("/api/v1/stations")
    public List<FuelStation> nearby(@RequestParam double latitude, @RequestParam double longitude,
                                    @RequestParam double bearing) {
        return stations.nearby(new GeoPoint(latitude, longitude), bearing);
    }
}
