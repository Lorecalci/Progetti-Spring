// src/main/java/com/mycompany/config/SecurityConfig.java
package com.mycompany.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Classe di configurazione per Spring Security.
 * Abilita la sicurezza web e la sicurezza a livello di metodo.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final AuthenticationProvider authenticationProvider;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter, AuthenticationProvider authenticationProvider) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.authenticationProvider = authenticationProvider;
    }

    /**
     * Configura la catena di filtri di sicurezza.
     * @param http L'oggetto HttpSecurity per la configurazione.
     * @return La catena di filtri configurata.
     * @throws Exception Se la configurazione non è valida.
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disabilita la protezione CSRF, poiché i token JWT sono immuni a questo tipo di attacco.
                .csrf(AbstractHttpConfigurer::disable)

                // Configura le regole di autorizzazione per le richieste HTTP.
                .authorizeHttpRequests(auth -> auth
                        // Permette a tutti di accedere agli endpoint di login E registrazione senza autenticazione.
                        .requestMatchers("/api/auth/login", "/api/auth/register").permitAll()
                        // Tutte le altre richieste devono essere autenticate.
                        .anyRequest().authenticated()
                )
                // Imposta la gestione delle sessioni su STATELESS, il che significa che l'applicazione
                // non creerà sessioni HTTP e si affiderà al token JWT per l'autenticazione.
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Imposta il provider di autenticazione personalizzato.
                .authenticationProvider(authenticationProvider)

                // Aggiunge il filtro JWT personalizzato prima del filtro di autenticazione standard di Spring.
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
