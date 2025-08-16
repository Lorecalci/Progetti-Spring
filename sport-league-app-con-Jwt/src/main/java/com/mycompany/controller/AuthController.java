// src/main/java/com/mycompany/controller/AuthController.java
package com.mycompany.controller;

import com.mycompany.dto.LoginRequest;
import com.mycompany.service.AuthenticationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Controller per la gestione delle richieste di autenticazione.
 * Espone l'endpoint per il login.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationService authenticationService;

    public AuthController(AuthenticationService authenticationService) {
        this.authenticationService = authenticationService;
    }

    /**
     * Endpoint per l'autenticazione dell'utente.
     * @param request L'oggetto LoginRequest contenente username e password.
     * @return Un ResponseEntity contenente il token JWT in caso di successo.
     */
    @PostMapping("/login")
    public ResponseEntity<String> authenticate(@RequestBody LoginRequest request) {
        String jwtToken = authenticationService.authenticate(request.getUsername(), request.getPassword());
        return ResponseEntity.ok(jwtToken);
    }
}
