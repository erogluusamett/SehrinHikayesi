package com.example.SehrinHikayesi.Config;

import com.example.SehrinHikayesi.Security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // 🔑 Global CORS Config
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*")); // <-- Tüm headerlara izin
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // 👈 burada global CORS bean kullanıyoruz
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/ai/**").permitAll()   // 🔥 BURAYA EKLEDİK
                        .requestMatchers("/api/users/username/**").permitAll()
                        .requestMatchers("/api/stories/by-username/**").permitAll()
                        .requestMatchers("/uploads/**", "/api/locations/create").permitAll()
                        .requestMatchers(HttpMethod.PUT, "/api/users/update-profile").permitAll()
                        .requestMatchers("/api/stories/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/stories/create").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/stories/upload-image/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/likes/create").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/likes/exists").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/likes/unlike").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/comments").permitAll()
                        .requestMatchers("/api/comments/**").permitAll()
                        .requestMatchers("/api/search/**").permitAll()
                        .requestMatchers("/api/users/username/**").permitAll()
                        .requestMatchers(
                                "/api/cities/count",
                                "/api/categories/count",
                                "/api/tags/count",
                                "/api/users/count",
                                "/api/stories/count",
                                "/api/users/count/today",
                                "/api/stories/count/today"
                        ).permitAll()
                        .requestMatchers("/api/tags/**", "/api/categories/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/users/**").permitAll()
                        .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasAuthority("ROLE_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/stories/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/categories/create").hasAuthority("ROLE_ADMIN")
                        .anyRequest().authenticated()
                )
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
