package com.mycompany.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.mycompany.repository.UserRepository;

@Configuration // Indica a Spring che questa classe contiene la configurazione
public class ApplicationConfig {

    private final UserRepository userRepository;

    // Costruttore per l'iniezione delle dipendenze.
    public ApplicationConfig(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // Metodo per definire come caricare i dettagli dell'utente.
    @Bean
    public UserDetailsService userDetailsService() {
        return username -> userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Utente non trovato"));
    }

    // L'AuthenticationProvider è il "motore" che gestisce l'autenticazione.
    // Il PasswordEncoder sarà iniettato automaticamente da Spring.
    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService());
        // Non è più necessario chiamare il metodo passwordEncoder() in questa classe,
        // Spring troverà il bean nella classe principale.
        // authProvider.setPasswordEncoder(passwordEncoder()); 
        return authProvider;
    }

    // Questo è il bean che ottiene l'AuthenticationManager da Spring.
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
