package com.mugila.ai_resume_screening_system.config;

import com.mugila.ai_resume_screening_system.service.JwtService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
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
public class SecurityConfig {

    // =====================================================
    // PASSWORD ENCODER (BCrypt)
    // =====================================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }


    // =====================================================
    // JWT FILTER
    // =====================================================

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter(
            JwtService jwtService) {

        return new JwtAuthenticationFilter(jwtService);
    }


    // =====================================================
    // CORS
    //
    // Needed only when the HTML is opened from another origin
    // (for example VS Code Live Server on port 5500).
    // When the pages are served by Spring Boot itself
    // (http://localhost:8080) CORS is not involved at all.
    // =====================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOriginPatterns(List.of(
                "http://localhost:*",
                "http://127.0.0.1:*"
        ));

        config.setAllowedMethods(List.of(
                "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));

        config.setAllowedHeaders(List.of(
                "Authorization", "Content-Type"
        ));

        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }


    // =====================================================
    // SECURITY FILTER CHAIN
    // =====================================================

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtAuthenticationFilter jwtAuthenticationFilter)
            throws Exception {

        http

                .csrf(csrf -> csrf.disable())

                .cors(Customizer.withDefaults())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                // =================================================
                // 401 = not logged in / bad token
                // 403 = logged in but wrong role
                // =================================================

                .exceptionHandling(ex -> ex

                        .authenticationEntryPoint((request, response, e) ->
                                writeJson(
                                        response,
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "Authentication required. Please login again."
                                )
                        )

                        .accessDeniedHandler((request, response, e) ->
                                writeJson(
                                        response,
                                        HttpServletResponse.SC_FORBIDDEN,
                                        "Access denied. You do not have permission for this action."
                                )
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        // CORS pre-flight
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                        // ---------- public HTML pages ----------
                        // (the page loads; every API it calls is protected,
                        //  and each page also checks the role in JavaScript)
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/login.html",
                                "/register.html",
                                "/dashboard.html",
                                "/hr-dashboard.html",
                                "/admin-dashboard.html",
                                "/resume.html",
                                "/github.html",
                                "/portfolio.html",
                                "/roadmap.html",
                                "/jobs.html",
                                "/interview.html",
                                "/report.html",
                                "/error"
                        ).permitAll()

                        .requestMatchers(
                                "/css/**",
                                "/js/**",
                                "/images/**",
                                "/favicon.ico"
                        ).permitAll()

                        // ---------- login / registration ----------
                        .requestMatchers(HttpMethod.POST,
                                "/user/login",
                                "/user/register",
                                "/user/register/hr"
                        ).permitAll()

                        // Registration page checks an invitation token
                        .requestMatchers(HttpMethod.GET,
                                "/hr/invitation/verify"
                        ).permitAll()

                        // ---------- ADMIN ----------
                        // (creating an HR invitation is an admin power)
                        .requestMatchers(
                                "/admin/**",
                                "/hr/invitation/create",
                                "/ai/**"
                        ).hasRole("ADMIN")

                        // ---------- HR ----------
                        .requestMatchers("/hr/**").hasRole("HR")

                        // HR job management
                        // (/job/add is what the HR dashboard really calls;
                        //  /job/create is kept as an alias)
                        .requestMatchers(HttpMethod.POST,
                                "/job/add",
                                "/job/create"
                        ).hasRole("HR")

                        .requestMatchers(HttpMethod.PUT,
                                "/job/update/**"
                        ).hasRole("HR")

                        .requestMatchers(HttpMethod.DELETE,
                                "/job/delete/**"
                        ).hasRole("HR")

                        // ---------- applications ----------
                        .requestMatchers(HttpMethod.POST,
                                "/application/apply"
                        ).hasRole("USER")

                        .requestMatchers(
                                "/application/all",
                                "/application/applicants/**",
                                "/application/status/**"
                        ).hasRole("HR")

                        // ---------- recruiter-only resume lists ----------
                        .requestMatchers(
                                "/resume/all",
                                "/resume/ranking"
                        ).hasAnyRole("HR", "ADMIN")

                        // ---------- everything else: any logged-in user ----------
                        .anyRequest().authenticated()
                )

                .formLogin(form -> form.disable())

                .httpBasic(basic -> basic.disable())

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }


    private static void writeJson(
            HttpServletResponse response,
            int status,
            String message) throws java.io.IOException {

        response.setStatus(status);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String reason = status == 401 ? "Unauthorized" : "Forbidden";

        response.getWriter().write(
                "{\"status\":" + status
                        + ",\"error\":\"" + reason + "\""
                        + ",\"message\":\"" + message + "\"}"
        );
    }
}
