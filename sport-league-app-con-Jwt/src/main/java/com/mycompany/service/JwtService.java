// src/main/java/com/mycompany/service/JwtService.java
package com.mycompany.service;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

/**
 * Servizio per la gestione dei token JSON Web Token (JWT).
 * Fornisce metodi per generare, estrarre e validare i token.
 */
@Service
public class JwtService {

    // La chiave segreta per firmare i token, caricata dal file application.properties.
    @Value("${application.security.jwt.secret-key}")
    private String secretKey;

    // La durata di validità del token, caricata dal file application.properties.
    @Value("${application.security.jwt.expiration}")
    private long jwtExpiration;

    /**
     * Estrae lo username (soggetto) dal token JWT.
     * @param token Il token JWT.
     * @return Lo username.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Estrae una specifica "claim" (informazione) dal token JWT.
     * @param token Il token JWT.
     * @param claimsResolver Funzione per risolvere la claim desiderata.
     * @param <T> Il tipo della claim.
     * @return La claim estratta.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Genera un token JWT per un utente specifico.
     * @param username Lo username dell'utente.
     * @return Il token JWT.
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return buildToken(claims, username, jwtExpiration);
    }
    
    /**
     * Genera un token JWT con claims aggiuntive.
     * @param extraClaims Le claims aggiuntive da includere.
     * @param username Lo username dell'utente.
     * @return Il token JWT.
     */
    public String generateToken(
            Map<String, Object> extraClaims,
            String username
    ) {
        return buildToken(extraClaims, username, jwtExpiration);
    }
    
    /**
     * Costruisce il token JWT.
     * @param extraClaims Le claims aggiuntive.
     * @param username Lo username.
     * @param expiration La durata di validità del token in millisecondi.
     * @return Il token JWT.
     */
    private String buildToken(
            Map<String, Object> extraClaims,
            String username,
            long expiration
    ) {
        return Jwts
                .builder()
                .setClaims(extraClaims)
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Verifica se un token JWT è valido.
     * @param token Il token JWT.
     * @param userDetails I dettagli dell'utente.
     * @return true se il token è valido, false altrimenti.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }

    /**
     * Verifica se un token JWT è scaduto.
     * @param token Il token JWT.
     * @return true se il token è scaduto, false altrimenti.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Estrae la data di scadenza dal token JWT.
     * @param token Il token JWT.
     * @return La data di scadenza.
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Estrae tutte le claims dal token JWT.
     * @param token Il token JWT.
     * @return Un oggetto Claims.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Restituisce la chiave di firma.
     * @return La chiave di firma.
     */
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}
