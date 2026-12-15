package ru.skypro.homework.config;

import static org.springframework.security.config.Customizer.withDefaults;

import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import ru.skypro.homework.dto.Role;

@Configuration
@SecurityScheme(
        name = WebSecurityConfig.BASIC_AUTH_SCHEME,
        type = SecuritySchemeType.HTTP,
        scheme = "basic")
public class WebSecurityConfig {

    public static final String BASIC_AUTH_SCHEME = "basicAuth";

    private static final String FRONTEND_ORIGIN = "http://localhost:3000";
    private static final String[] RESOURCE_PATHS = {"/ads", "/ads/**", "/comments/**", "/users/**"};
    private static final String[] MARKETPLACE_ROLES = {Role.USER.name(), Role.ADMIN.name()};
    private static final String[] PUBLIC_DOCUMENTATION = {
        "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**"
    };

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http.csrf(csrf -> csrf.disable())
                .cors(withDefaults())
                .sessionManagement(
                        sessions -> sessions.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(
                        authorization ->
                                authorization
                                        .mvcMatchers(PUBLIC_DOCUMENTATION)
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.POST, "/login", "/register")
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.GET, "/ads")
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.GET, "/images/*")
                                        .permitAll()
                                        .mvcMatchers(HttpMethod.POST, RESOURCE_PATHS)
                                        .hasAnyRole(MARKETPLACE_ROLES)
                                        .mvcMatchers(HttpMethod.PATCH, RESOURCE_PATHS)
                                        .hasAnyRole(MARKETPLACE_ROLES)
                                        .mvcMatchers(HttpMethod.PUT, RESOURCE_PATHS)
                                        .hasAnyRole(MARKETPLACE_ROLES)
                                        .mvcMatchers(HttpMethod.DELETE, RESOURCE_PATHS)
                                        .hasAnyRole(MARKETPLACE_ROLES)
                                        .anyRequest()
                                        .authenticated())
                .httpBasic(withDefaults())
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(List.of(FRONTEND_ORIGIN));
        cors.setAllowedMethods(List.of("GET", "POST", "PATCH", "PUT", "DELETE", "OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        cors.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cors);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
