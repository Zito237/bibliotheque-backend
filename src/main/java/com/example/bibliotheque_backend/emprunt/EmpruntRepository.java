package com.example.bibliotheque_backend.emprunt;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface EmpruntRepository extends JpaRepository<Emprunt, Long> {

    // Recherche par livre
    List<Emprunt> findByLivreId(Long livreId);

    Page<Emprunt> findByLivreId(Long livreId, Pageable pageable);

    List<Emprunt> findByLivreIdAndStatut(Long livreId, Emprunt.StatutEmprunt statut);

    // Recherche par membre
    List<Emprunt> findByMembreId(Long membreId);

    Page<Emprunt> findByMembreId(Long membreId, Pageable pageable);

    List<Emprunt> findByMembreIdAndStatut(Long membreId, Emprunt.StatutEmprunt statut);

    // Recherche par statut
    Page<Emprunt> findByStatut(Emprunt.StatutEmprunt statut, Pageable pageable);

    List<Emprunt> findByStatut(Emprunt.StatutEmprunt statut);

    // Emprunts en cours
    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_COURS' OR e.statut = 'EN_RETARD'")
    List<Emprunt> findAllEmpruntsEnCours();

    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_COURS' OR e.statut = 'EN_RETARD'")
    Page<Emprunt> findAllEmpruntsEnCours(Pageable pageable);

    // Emprunts en retard
    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_RETARD' OR " +
            "(e.statut = 'EN_COURS' AND e.dateRetourPrevue < CURRENT_DATE)")
    List<Emprunt> findAllEmpruntsEnRetard();

    @Query("SELECT e FROM Emprunt e WHERE e.statut = 'EN_RETARD' OR " +
            "(e.statut = 'EN_COURS' AND e.dateRetourPrevue < CURRENT_DATE)")
    Page<Emprunt> findAllEmpruntsEnRetard(Pageable pageable);

    // Emprunts retournés
//    Page<Emprunt> findByStatut(Emprunt.StatutEmprunt statut, Pageable pageable);

    // Vérifier si un livre est emprunté
    @Query("SELECT COUNT(e) > 0 FROM Emprunt e " +
            "WHERE e.livre.id = :livreId AND e.statut IN ('EN_COURS', 'EN_RETARD')")
    boolean isLivreEmprunte(@Param("livreId") Long livreId);

    // Compter les emprunts en cours d'un membre
    @Query("SELECT COUNT(e) FROM Emprunt e " +
            "WHERE e.membre.id = :membreId AND e.statut IN ('EN_COURS', 'EN_RETARD')")
    long countEmpruntsEnCoursByMembre(@Param("membreId") Long membreId);

    // Emprunts devant être retournés aujourd'hui
    @Query("SELECT e FROM Emprunt e WHERE e.dateRetourPrevue = CURRENT_DATE " +
            "AND e.statut IN ('EN_COURS', 'EN_RETARD')")
    List<Emprunt> findEmpruntsARetournerAujourdhui();

    // Emprunts par période
    @Query("SELECT e FROM Emprunt e WHERE e.dateEmprunt BETWEEN :debut AND :fin")
    List<Emprunt> findByDateEmpruntBetween(@Param("debut") LocalDate debut,
                                           @Param("fin") LocalDate fin);

    @Query("SELECT e FROM Emprunt e WHERE e.dateRetourEffective BETWEEN :debut AND :fin")
    List<Emprunt> findByDateRetourBetween(@Param("debut") LocalDate debut,
                                          @Param("fin") LocalDate fin);


    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.statut = 'RETOURNE'")
    long countEmpruntsRetournes();
    @Query("SELECT AVG(e.penalite) FROM Emprunt e WHERE e.penalite > 0")
    BigDecimal averagePenalite();
    @Query("SELECT e.livre.id, COUNT(e) as freq FROM Emprunt e " +
            "GROUP BY e.livre.id ORDER BY freq DESC")
    List<Object[]> findTopLivresEmpruntes(Pageable pageable);
    @Query("SELECT e.membre.id, COUNT(e) as freq FROM Emprunt e " +
            "GROUP BY e.membre.id ORDER BY freq DESC")
    List<Object[]> findTopMembresEmprunteurs(Pageable pageable);

    // Mise à jour des statuts
    @Modifying
    @Query("UPDATE Emprunt e SET e.statut = 'EN_RETARD' " +
            "WHERE e.statut = 'EN_COURS' AND e.dateRetourPrevue < CURRENT_DATE")
    int updateStatutsEnRetard();

    @Modifying
    @Query("UPDATE Emprunt e SET e.penalite = :penalite WHERE e.id = :id")
    int updatePenalite(@Param("id") Long id, @Param("penalite") Double penalite);

    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.statut = :statut")
    long countByStatut(@Param("statut") Emprunt.StatutEmprunt statut);

    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.statut = 'EN_RETARD' OR (e.statut = 'EN_COURS' AND e.dateRetourPrevue < CURRENT_DATE)")
    long countEmpruntsEnRetard();

    @Query("SELECT COUNT(e) FROM Emprunt e WHERE e.dateEmprunt BETWEEN :debut AND :fin")
    long countByDateEmpruntBetween(@Param("debut") LocalDate debut, @Param("fin") LocalDate fin);
}
