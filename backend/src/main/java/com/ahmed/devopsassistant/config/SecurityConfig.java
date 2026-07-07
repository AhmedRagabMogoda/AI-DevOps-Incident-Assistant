package com.ahmed.devopsassistant.config;

import com.ahmed.devopsassistant.security.CustomUserDetailsService;
import com.ahmed.devopsassistant.security.RestAccessDeniedHandler;
import com.ahmed.devopsassistant.security.RestAuthenticationEntryPoint;
import com.ahmed.devopsassistant.security.jwt.JwtAuthenticationFilter;
import com.ahmed.devopsassistant.security.jwt.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

/**
 * Stateless, JWT-based security configuration.
 *
 * - No sessions: every request must carry its own bearer token.
 * - CSRF disabled: irrelevant for a token-based API with no cookie auth.
 * - Method security enabled so endpoints can use @PreAuthorize("hasRole('ADMIN')")
 *   instead of sprawling URL rules (used starting Phase 3 for service management).
 *
 * Phase 3 fix: JwtAuthenticationFilter is constructed directly here (not
 * injected as a bean) to avoid Spring Boot double-registering it as both a
 * generic servlet filter AND a Spring Security chain filter.
 *
 * Audit fix (post-Phase 7): CORS was entirely missing. Enabled here via a
 * dedicated CorsConfigurationSource bean (see CorsConfig), and CORS preflight
 * (OPTIONS) requests are explicitly permitted so the browser's preflight
 * check never gets a 401/403 before the real request is even sent.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    // /actuator/prometheus is unauthenticated so the Prometheus container can scrape
    // it directly (Prometheus doesn't speak JWT). Acceptable within the private Docker
    // network used here; an internet-facing deployment should restrict it further
    // (network policy, mTLS, or basic auth in front of the scrape endpoint).
    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/v1/auth/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/api-docs/**",
            "/v3/api-docs/**",
            "/actuator/health",
            "/actuator/health/**",
            "/actuator/prometheus"
    };

    private final CustomUserDetailsService userDetailsService;
    private final JwtTokenProvider jwtTokenProvider;
    private final RestAuthenticationEntryPoint restAuthenticationEntryPoint;
    private final RestAccessDeniedHandler restAccessDeniedHandler;
    private final CorsConfigurationSource corsConfigurationSource;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        JwtAuthenticationFilter jwtAuthenticationFilter =
                new JwtAuthenticationFilter(jwtTokenProvider, userDetailsService);

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(restAuthenticationEntryPoint)
                        .accessDeniedHandler(restAccessDeniedHandler))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
