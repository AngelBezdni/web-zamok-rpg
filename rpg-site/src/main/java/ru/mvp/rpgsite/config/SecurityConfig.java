package ru.mvp.rpgsite.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import ru.mvp.rpgsite.world.AppBearerFilter;

@Configuration
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, AppBearerFilter bearerFilter) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/register",
                                "/register/confirm",
                                "/register/resend",
                                "/login",
                                "/forgot-password",
                                "/reset-password",
                                "/company",
                                "/requisites",
                                "/contacts",
                                "/complaints",
                                "/privacy",
                                "/terms",
                                "/offer",
                                "/refund",
                                "/css/**",
                                "/img/**",
                                "/app",
                                "/app/**",
                                "/download/**",
                                "/api/internal/**",
                                "/api/payments/alfa/notify",
                                "/api/v1/world/auth/login",
                                "/api/v1/world/auth/refresh",
                                "/api/v1/world/auth/register",
                                "/api/v1/world/auth/confirm",
                                "/api/v1/world/auth/resend",
                                "/api/v1/world/auth/forgot",
                                "/api/v1/world/auth/reset",
                                "/error"
                        ).permitAll()
                        .requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/profile", false)
                        .failureUrl("/login?error")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .permitAll()
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers(
                        "/api/internal/**",
                        "/api/payments/alfa/notify",
                        "/api/v1/world/**"
                ))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(worldAwareEntryPoint()))
                .addFilterBefore(bearerFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    private AuthenticationEntryPoint worldAwareEntryPoint() {
        return (request, response, authException) -> writeUnauthorized(request, response);
    }

    private static void writeUnauthorized(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String path = request.getRequestURI();
        if (path != null && path.startsWith("/api/v1/world/")) {
            AppBearerFilter.writeUnauthorized(response);
            return;
        }
        response.sendRedirect("/login");
    }
}
