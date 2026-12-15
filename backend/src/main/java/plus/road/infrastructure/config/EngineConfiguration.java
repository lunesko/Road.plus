package plus.road.infrastructure.config;

import java.net.http.HttpClient;
import java.time.Duration;
import org.springframework.context.annotation.*;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;
import plus.road.application.service.RouteAnalysisService;
import plus.road.domain.port.in.AnalyzeRoute;
import plus.road.domain.port.out.*;
import plus.road.domain.service.FuelPhysicsEngine;

@Configuration
public class EngineConfiguration {
    @Bean
    RestClient geoClient() {
        var http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(3)).build();
        var factory = new JdkClientHttpRequestFactory(http);
        factory.setReadTimeout(Duration.ofSeconds(6));
        return RestClient.builder().requestFactory(factory).defaultHeader("User-Agent", "Road.plus-MVP/1").build();
    }

    @Bean
    AnalyzeRoute analysis(RoutingPort routing, ElevationPort elevation) {
        return new RouteAnalysisService(routing, elevation, new FuelPhysicsEngine());
    }
}
