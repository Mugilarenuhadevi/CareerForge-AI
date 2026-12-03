package com.mugila.ai_resume_screening_system.config;

import com.mugila.ai_resume_screening_system.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    // =====================================================
    // JWT SERVICE
    // =====================================================

    private final JwtService jwtService;


    // =====================================================
    // CONSTRUCTOR
    // =====================================================

    public JwtAuthenticationFilter(
            JwtService jwtService) {

        this.jwtService = jwtService;
    }


    // =====================================================
    // FILTER
    // =====================================================

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {


        // =================================================
        // GET AUTHORIZATION HEADER
        // =================================================

        String authorizationHeader =
                request.getHeader("Authorization");


        // =================================================
        // NO TOKEN
        // =================================================

        if (authorizationHeader == null
                || !authorizationHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }


        // =================================================
        // EXTRACT TOKEN
        // =================================================

        String token =
                authorizationHeader.substring(7).trim();


        // =================================================
        // EMPTY TOKEN
        // =================================================

        if (token.isEmpty()) {

            filterChain.doFilter(request, response);
            return;
        }


        try {

            // =================================================
            // EXTRACT EMAIL
            // =================================================

            String email =
                    jwtService.extractEmail(token);


            // =================================================
            // EXTRACT ROLE
            // =================================================

            String role =
                    jwtService.extractRole(token);


            // =================================================
            // VALIDATE BASIC TOKEN DATA
            // =================================================

            if (email == null || email.isBlank()) {

                System.out.println(
                        "JWT TOKEN INVALID: Email missing"
                );

                filterChain.doFilter(request, response);
                return;
            }


            if (role == null || role.isBlank()) {

                System.out.println(
                        "JWT TOKEN INVALID: Role missing"
                );

                filterChain.doFilter(request, response);
                return;
            }


            // =================================================
            // CHECK TOKEN VALIDITY
            // =================================================

            if (!jwtService.isTokenValid(
                    token,
                    email)) {

                System.out.println(
                        "===================================="
                );

                System.out.println(
                        "JWT TOKEN INVALID"
                );

                System.out.println(
                        "Reason: Token expired or email mismatch"
                );

                System.out.println(
                        "===================================="
                );

                filterChain.doFilter(request, response);
                return;
            }


            // =================================================
            // CHECK EXISTING AUTHENTICATION
            // =================================================

            if (SecurityContextHolder
                    .getContext()
                    .getAuthentication() == null) {


                // =================================================
                // CREATE ROLE AUTHORITY
                // =================================================

                SimpleGrantedAuthority authority =
                        new SimpleGrantedAuthority(
                                "ROLE_" + role.toUpperCase()
                        );


                // =================================================
                // CREATE AUTHENTICATION
                // =================================================

                UsernamePasswordAuthenticationToken
                        authentication =
                        new UsernamePasswordAuthenticationToken(
                                email,
                                null,
                                Collections.singletonList(
                                        authority
                                )
                        );


                // =================================================
                // SET AUTHENTICATION
                // =================================================

                SecurityContextHolder
                        .getContext()
                        .setAuthentication(
                                authentication
                        );


                // =================================================
                // DEBUG LOG
                // =================================================

                System.out.println(
                        "===================================="
                );

                System.out.println(
                        "JWT TOKEN VALID"
                );

                System.out.println(
                        "Email: " + email
                );

                System.out.println(
                        "Role: " + role
                );

                System.out.println(
                        "Authority: ROLE_" +
                                role.toUpperCase()
                );

                System.out.println(
                        "===================================="
                );
            }


        } catch (Exception e) {

            System.out.println(
                    "===================================="
            );

            System.out.println(
                    "JWT TOKEN INVALID"
            );

            System.out.println(
                    "Reason: " + e.getMessage()
            );

            System.out.println(
                    "===================================="
            );

            /*
             * Authentication is NOT created.
             *
             * Spring Security will reject protected
             * endpoints later.
             */
        }


        // =================================================
        // CONTINUE FILTER CHAIN
        // =================================================

        filterChain.doFilter(
                request,
                response
        );
    }
}