package com.syssage.SysSageBackend.config;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Collections;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String token = authHeader.substring(7);
            Claims claims = jwtUtil.parseToken(token);
            String tokenType = claims.get("type", String.class);
            Long userId = Long.parseLong(claims.getSubject());

            // Set authentication based on token type
            UsernamePasswordAuthenticationToken authentication = null;

            switch (tokenType) {
                case "access":
                    // For user access tokens
                    authentication = new UsernamePasswordAuthenticationToken(
                            userId,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("USER"))
                    );
                    break;

                case "agent":
                    // For agent tokens
                    String machineName = claims.get("machine", String.class);
                    authentication = new UsernamePasswordAuthenticationToken(
                            userId + ":" + machineName,
                            null,
                            Collections.singletonList(new SimpleGrantedAuthority("AGENT"))
                    );

                    // Store additional agent info in request attributes
                    request.setAttribute("userId", userId);
                    request.setAttribute("machineName", machineName);
                    break;

                case "refresh":
                case "agent_refresh":
                    // Refresh tokens should not provide general access
                    // They are only valid for refresh endpoints
                    if (request.getRequestURI().contains("/refresh")) {
                        authentication = new UsernamePasswordAuthenticationToken(
                                userId,
                                null,
                                Collections.singletonList(new SimpleGrantedAuthority("REFRESH"))
                        );
                        request.setAttribute("tokenType", tokenType);
                        if ("agent_refresh".equals(tokenType)) {
                            request.setAttribute("machineName", claims.get("machine", String.class));
                        }
                    }
                    break;

                default:
                    // Invalid token type
                    filterChain.doFilter(request, response);
                    return;
            }

            if (authentication != null) {
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }

        } catch (Exception e) {
            // Invalid token - continue without authentication
            logger.debug("Invalid JWT token: " + e.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}
