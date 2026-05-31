package com.community.groupbuying.config;

import com.community.groupbuying.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtUtil jwtUtil;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // 公开接口
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/uploads/**").permitAll()
                .requestMatchers("/api/activities").permitAll()
                .requestMatchers("/api/activity/list").permitAll()
                .requestMatchers("/api/activity/active").permitAll()
                .requestMatchers("/api/activity/**").permitAll()
                .requestMatchers("/api/products/*/reviews").permitAll()
                .requestMatchers("/api/review/product/**").permitAll()
                .requestMatchers("/api/product/list").permitAll()
                .requestMatchers("/api/product/detail/**").permitAll()
                .requestMatchers("/api/product/*").permitAll()
                .requestMatchers("/api/category/**").permitAll()
                .requestMatchers("/api/group/product/**").permitAll()
                .requestMatchers("/api/group/*/").permitAll()
                .requestMatchers("/h2-console/**").permitAll()

                // 管理员接口
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/statistics/**").hasRole("ADMIN")
                .requestMatchers("/api/coupon/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/inventory/**").hasRole("ADMIN")

                // 团长接口
                .requestMatchers("/api/commission/**").hasAnyRole("ADMIN", "LEADER")

                // 供应商接口
                .requestMatchers("/api/supplier/**").hasAnyRole("ADMIN", "SUPPLIER")

                // 其他接口需要认证
                .anyRequest().authenticated()
            )
            .addFilterBefore(new JwtAuthenticationFilter(jwtUtil), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
