package com.booknest.wallet_service.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@AllArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // ── Primary: Trust headers forwarded by the API Gateway ──────────────
        // The gateway already validated the JWT and injects X-User-Id / X-User-Role.
        // Using these headers avoids re-validating the JWT here (charset issues, etc.)
        String gatewayUserId = request.getHeader("X-User-Id");
        String gatewayRole   = request.getHeader("X-User-Role");

        if (gatewayUserId != null && gatewayRole != null) {
            var authority = new SimpleGrantedAuthority("ROLE_" + gatewayRole);
            var auth = new UsernamePasswordAuthenticationToken(
                    gatewayUserId, null, List.of(authority));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } else {
            // ── Fallback: Parse JWT directly (direct service calls / Swagger) ─
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                if (jwtUtil.validateToken(token)) {
                    String email = jwtUtil.extractEmail(token);
                    String role  = jwtUtil.extractRole(token);
                    var authority = new SimpleGrantedAuthority("ROLE_" + role);
                    var auth = new UsernamePasswordAuthenticationToken(
                            email, null, List.of(authority));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}