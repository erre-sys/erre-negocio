package ec.com.erre.business.infrastructure.config;

import java.time.Duration;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * The login of Keycloak, on another origin, reads the brand with {@code GET /brand} to paint itself
 * (ADR 0032). Only that request and only from the configured origins ({@code
 * erre.brand.login-origins}, e.g. {@code https://auth.dev.erre.cloud}); no cookies or tokens. The
 * app itself is on the same origin as the API and needs no CORS.
 */
@Configuration
class CorsConfig {

    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${erre.brand.login-origins:}") List<String> loginOrigins) {
        var source = new UrlBasedCorsConfigurationSource();
        var origins = loginOrigins.stream().map(String::strip).filter(o -> !o.isEmpty()).toList();
        if (!origins.isEmpty()) {
            var brand = new CorsConfiguration();
            brand.setAllowedOrigins(origins);
            brand.setAllowedMethods(List.of(HttpMethod.GET.name()));
            brand.setAllowedHeaders(List.of("Accept", "If-None-Match"));
            brand.setExposedHeaders(List.of("ETag"));
            brand.setAllowCredentials(false);
            brand.setMaxAge(Duration.ofHours(1));
            source.registerCorsConfiguration("/brand", brand);
        }
        return source;
    }
}
