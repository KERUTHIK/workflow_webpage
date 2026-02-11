package com.workflow.workflow_platform.config;

import com.workflow.workflow_platform.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()

                        .requestMatchers("/manager/**")
                        .hasRole("MANAGER")

                        .requestMatchers("/admin/**")
                        .hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/workflows")
                        .hasAnyRole("ADMIN", "MANAGER")

                        .requestMatchers(HttpMethod.GET, "/workflows/employee/**")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.PUT, "/workflows/*/submit")
                        .hasRole("EMPLOYEE")

                        .requestMatchers(HttpMethod.PUT, "/workflows/*/approve")
                        .hasRole("MANAGER")

                        .requestMatchers(HttpMethod.PUT, "/workflows/*/reject")
                        .hasRole("MANAGER")

                        .requestMatchers("/workflows/dashboard")
                        .hasAnyRole("ADMIN", "MANAGER")

                        .anyRequest().authenticated()
                )


                .addFilterBefore(jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
