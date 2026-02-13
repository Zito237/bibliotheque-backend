package com.example.bibliotheque_backend.membre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface MembreRepository extends JpaRepository<Membre, Long> {

    Optional<Membre> findByNumero(String numero);

    Optional<Membre> findByEmail(String email);

    Page<Membre> findByNomContainingIgnoreCase(String nom, Pageable pageable);

    Page<Membre> findByPrenomContainingIgnoreCase(String prenom, Pageable pageable);

    Page<Membre> findByActif(Boolean actif, Pageable pageable);

    @Query("SELECT m FROM Membre m WHERE " +
            "LOWER(m.nom) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(m.prenom) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(m.email) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(m.numero) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Membre> searchMembres(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT m FROM Membre m WHERE " +
            "(:nom IS NULL OR LOWER(m.nom) LIKE LOWER(CONCAT('%', :nom, '%'))) AND " +
            "(:prenom IS NULL OR LOWER(m.prenom) LIKE LOWER(CONCAT('%', :prenom, '%'))) AND " +
            "(:email IS NULL OR LOWER(m.email) LIKE LOWER(CONCAT('%', :email, '%'))) AND " +
            "(:actif IS NULL OR m.actif = :actif)")
    Page<Membre> searchMembresAvancee(
            @Param("nom") String nom,
            @Param("prenom") String prenom,
            @Param("email") String email,
            @Param("actif") Boolean actif,
            Pageable pageable);

    @Query("SELECT m FROM Membre m ORDER BY m.dateInscription DESC")
    Page<Membre> findMembresRecents(Pageable pageable);

    @Query("SELECT m FROM Membre m WHERE m.dateInscription BETWEEN :startDate AND :endDate")
    List<Membre> findMembresInscritsEntre(@Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);

    @Query("SELECT COUNT(m) FROM Membre m WHERE m.actif = true")
    long countMembresActifs();

    @Query("SELECT m FROM Membre m WHERE m.penalitesTotal > 0 ORDER BY m.penalitesTotal DESC")
    Page<Membre> findMembresAvecPenalites(Pageable pageable);

    boolean existsByEmail(String email);

    boolean existsByNumero(String numero);
}