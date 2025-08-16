// src/main/java/com/mycompany/service/PlayerAuthenticationService.java
package com.mycompany.service;

import com.mycompany.repository.PlayerRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Servizio di autenticazione per i giocatori.
 * Implementa UserDetailsService di Spring Security per caricare i dettagli dell'utente.
 */
@Service
public class PlayerAuthenticationService implements UserDetailsService {

    private final PlayerRepository playerRepository;

    public PlayerAuthenticationService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    /**
     * Carica un utente per username, come richiesto da Spring Security.
     * @param username Lo username (nel nostro caso, l'email del giocatore).
     * @return I dettagli dell'utente.
     * @throws UsernameNotFoundException Se l'utente non viene trovato.
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Cerca il giocatore nel repository.
        // Assumiamo che l'username corrisponda all'email del giocatore.
        // Se il giocatore non viene trovato, lancia un'eccezione.
        return playerRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato con email: " + username));
    }
}
