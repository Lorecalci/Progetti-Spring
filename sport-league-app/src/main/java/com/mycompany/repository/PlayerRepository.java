package com.mycompany.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mycompany.datamodel.Player;

/**
 * Interfaccia Repository per l'entità Player.
 * Estende JpaRepository per fornire metodi CRUD standard.
 */
@Repository
public interface PlayerRepository extends JpaRepository<Player, Long> {

    /**
     * Trova un giocatore tramite il suo ID.
     * Optional è usato per gestire il caso in cui il giocatore non venga trovato.
     * @param id L'ID del giocatore.
     * @return Un Optional contenente il giocatore se trovato, altrimenti vuoto.
     */
    Optional<Player> findById(Long id);

    /**
     * Trova un giocatore tramite il suo nome e cognome.
     * @param firstName Il nome del giocatore.
     * @param lastName Il cognome del giocatore.
     * @return Un Optional contenente il giocatore se trovato, altrimenti vuoto.
     */
    Optional<Player> findByLastNameIgnoreCaseAndFirstNameIgnoreCase(String lastName, String firstName);
}

