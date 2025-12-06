package com.restaurant.reservation_api.config;

import com.restaurant.reservation_api.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // ✅ Allow Swagger and API documentation paths
        if (isPublicPath(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Debug logs
        System.out.println("=== JWT Filter Debug Info ===");
        System.out.println("Request Path: " + request.getRequestURI());
        System.out.println("Authorization Header: "
                + (authHeader != null ? authHeader.substring(0, Math.min(50, authHeader.length())) + "..." : "null"));

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("No Bearer token, skipping validation");
            filterChain.doFilter(request, response);
            return;
        }

        jwt = authHeader.substring(7);
        System.out.println(
                "Extracted JWT: " + (jwt != null ? jwt.substring(0, Math.min(50, jwt.length())) + "..." : "null"));

        try {
            username = jwtService.extractUsername(jwt);
            System.out.println("Username extracted from JWT: " + username);

            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                System.out.println("Loading user details: " + username);
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                System.out.println("User details loaded successfully: " + userDetails.getUsername());

                if (jwtService.isTokenValid(jwt, userDetails)) {
                    System.out.println("JWT validation successful, setting authentication");
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    System.out.println("Authentication set: " + userDetails.getUsername());
                } else {
                    System.out.println("JWT validation failed");
                }
            } else {
                System.out.println("Username is null or authentication already exists");
            }
        } catch (Exception e) {
            System.err.println("JWT processing exception: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
        }

        System.out.println("=== JWT Filter End ===");
        filterChain.doFilter(request, response);
    }

    private boolean isPublicPath(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/swagger-ui") ||
                path.startsWith("/v3/api-docs") ||
                path.startsWith("/api-docs") ||
                path.startsWith("/h2-console") ||
                path.startsWith("/api/auth");
    }
}