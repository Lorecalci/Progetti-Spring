package com.mycompany.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.mycompany.datamodel.Team;

/**
 * Interfaccia Repository per l'entità Team.
 * Estende JpaRepository per fornire metodi CRUD standard.
 */
@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    /**
     * Trova una squadra tramite il suo ID.
     * Optional è usato per gestire il caso in cui la squadra non venga trovata.
     * @param id L'ID della squadra.
     * @return Un Optional contenente la squadra se trovata, altrimenti vuoto.
     */
    Optional<Team> findById(Long id);

    /**
     * Trova una squadra tramite il suo nome.
     * @param name Il nome della squadra.
     * @return Un Optional contenente la squadra se trovata, altrimenti vuoto.
     */
    Optional<Team> findByNameIgnoreCase(String name);
}
