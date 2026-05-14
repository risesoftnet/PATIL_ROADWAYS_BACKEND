package com.patilroadwaysbackend.configurations;

import com.patilroadwaysbackend.configurations.jwt.JwtAuthenticationEntryPoint;
import com.patilroadwaysbackend.configurations.jwt.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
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

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfigure {

    @Autowired
    private JwtAuthenticationFilter jwtRequestFilter;

    @Autowired
    private JwtAuthenticationEntryPoint point;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity security) throws Exception {
        return security.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    auth.requestMatchers("/api/service/login", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html", "/api/memo/re-correct-memo","/api/service/test", "/chat","/auth/**",
                                    "/api/service/is-token-expired",
                                    "/api/lr/get-by-lr-number",
                                    "/api/memo/get-memo-by-lr-number",
                                    "/",
                                    "/index.html",
                                    "/assets/**",
                                    "/*.js",
                                    "/*.css",
                                    "/*.js",
                                    "/*.css",
                                    "/*.html",
                                    "/*.ico",
                                    "/manifest.webmanifest",
                                    "/notification-tone.mp3",
                                    "/*.png",
                                    "/*.jpg",
                                    "/*.woff",
                                    "/*.woff2",
                                    "/*.ttf",
                                    "/*.svg",
                                    "/*.json",
                                    "/*.ico",
                                    "/api/user-management/get-all-roles").permitAll()
                            .requestMatchers(HttpMethod.OPTIONS).permitAll()
                            .anyRequest().authenticated();
                })
                .exceptionHandling(ex -> ex.authenticationEntryPoint(point))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtRequestFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }
}
