// src/main/java/com/mycompany/config/JwtAuthenticationFilter.java
package com.mycompany.config;

import com.mycompany.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

/**
 * Filtro per l'autenticazione JWT che intercetta ogni richiesta HTTP
 * per validare il token JWT e impostare il contesto di sicurezza.
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // 1. Controlla se l'header di autorizzazione è presente e ha il formato corretto.
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. Estrae il token JWT e l'username.
        jwt = authHeader.substring(7);
        username = jwtService.extractUsername(jwt);

        // 3. Se l'username è valido e non c'è già un'autenticazione nel contesto di sicurezza.
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // 4. Carica i dettagli dell'utente.
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);

            // 5. Valida il token.
            if (jwtService.isTokenValid(jwt, userDetails)) {
                // 6. Crea un oggetto di autenticazione e lo imposta nel contesto di sicurezza.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        
        // 7. Continua la catena dei filtri.
        filterChain.doFilter(request, response);
    }
}
