// src/main/java/com/mycompany/service/AuthenticationService.java
package com.mycompany.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

/**
 * Servizio per la gestione dell'autenticazione.
 * Interagisce con l'AuthenticationManager per autenticare gli utenti
 * e con il JwtService per generare i token JWT.
 */
@Service
public class AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthenticationService(AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    /**
     * Autentica un utente tramite username e password.
     * @param username L'username dell'utente.
     * @param password La password dell'utente.
     * @return Il token JWT generato in caso di autenticazione riuscita.
     */
    public String authenticate(String username, String password) {
        // Tenta di autenticare l'utente con l'AuthenticationManager.
        // Se le credenziali non sono valide, verrà lanciata un'eccezione AuthenticationException.
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        // Se l'autenticazione ha successo, genera un token JWT.
        if (authentication.isAuthenticated()) {
            return jwtService.generateToken(username);
        } else {
            // Questo blocco non dovrebbe essere raggiunto in condizioni normali,
            // poiché l'AuthenticationManager lancia un'eccezione in caso di fallimento.
            throw new RuntimeException("Autenticazione fallita.");
        }
    }
}
