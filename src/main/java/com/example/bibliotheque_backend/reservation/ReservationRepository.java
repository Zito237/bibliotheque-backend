package com.example.bibliotheque_backend.reservation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Recherche par livre
    List<Reservation> findByLivreId(Long livreId);

    Page<Reservation> findByLivreId(Long livreId, Pageable pageable);

    List<Reservation> findByLivreIdAndStatutIn(Long livreId, List<Reservation.StatutReservation> statuts);

    // Recherche par membre
    List<Reservation> findByMembreId(Long membreId);

    Page<Reservation> findByMembreId(Long membreId, Pageable pageable);

    List<Reservation> findByMembreIdAndStatutIn(Long membreId, List<Reservation.StatutReservation> statuts);

    // Recherche par statut
    Page<Reservation> findByStatut(Reservation.StatutReservation statut, Pageable pageable);

    List<Reservation> findByStatut(Reservation.StatutReservation statut);

    // Réservations actives (EN_ATTENTE ou ACTIVE)
    @Query("SELECT r FROM Reservation r WHERE r.statut IN ('EN_ATTENTE', 'ACTIVE')")
    List<Reservation> findAllReservationsActives();

    @Query("SELECT r FROM Reservation r WHERE r.statut IN ('EN_ATTENTE', 'ACTIVE')")
    Page<Reservation> findAllReservationsActives(Pageable pageable);

    // Vérifier si un membre a déjà une réservation active pour un livre
    @Query("SELECT COUNT(r) > 0 FROM Reservation r " +
            "WHERE r.livre.id = :livreId AND r.membre.id = :membreId " +
            "AND r.statut IN ('EN_ATTENTE', 'ACTIVE')")
    boolean existsReservationActive(@Param("livreId") Long livreId,
                                    @Param("membreId") Long membreId);

    // Compter les réservations en attente pour un livre
    @Query("SELECT COUNT(r) FROM Reservation r " +
            "WHERE r.livre.id = :livreId AND r.statut = 'EN_ATTENTE'")
    long countReservationsEnAttente(@Param("livreId") Long livreId);

    // Récupérer la prochaine réservation à notifier
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.livre.id = :livreId AND r.statut = 'EN_ATTENTE' " +
            "ORDER BY r.dateReservation ASC")
    List<Reservation> findProchainesReservations(@Param("livreId") Long livreId, Pageable pageable);

    // Réservations à notifier (livre disponible et réservation en attente)
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.livre.disponible = true AND r.statut = 'EN_ATTENTE' " +
            "ORDER BY r.dateReservation ASC")
    List<Reservation> findReservationsANotifier();

    // Réservations expirées
    @Query("SELECT r FROM Reservation r " +
            "WHERE r.dateExpiration < CURRENT_DATE " +
            "AND r.statut IN ('EN_ATTENTE', 'ACTIVE')")
    List<Reservation> findReservationsExpirees();

    // Mettre à jour les positions dans la file d'attente
    @Modifying
    @Query("UPDATE Reservation r SET r.position = :position WHERE r.id = :id")
    int updatePosition(@Param("id") Long id, @Param("position") Integer position);

    // Compter les réservations par période
    @Query("SELECT COUNT(r) FROM Reservation r WHERE r.dateReservation BETWEEN :debut AND :fin")
    long countByDateReservationBetween(@Param("debut") LocalDate debut,
                                       @Param("fin") LocalDate fin);

    @Query("SELECT r FROM Reservation r WHERE r.dateReservation BETWEEN :debut AND :fin")
    List<Reservation> findByDateReservationBetween(@Param("debut") LocalDate debut,
                                                   @Param("fin") LocalDate fin);

    // Statistiques
    @Query("SELECT r.livre.id, COUNT(r) as freq FROM Reservation r " +
            "WHERE r.statut IN ('TERMINEE', 'ACTIVE') " +
            "GROUP BY r.livre.id ORDER BY freq DESC")
    List<Object[]> findTopLivresReserves(Pageable pageable);

    @Query("SELECT r.membre.id, COUNT(r) as freq FROM Reservation r " +
            "GROUP BY r.membre.id ORDER BY freq DESC")
    List<Object[]> findTopMembresReserveurs(Pageable pageable);

    // Expiration automatique
    @Modifying
    @Query("UPDATE Reservation r SET r.statut = 'EXPIREE' " +
            "WHERE r.dateExpiration < CURRENT_DATE " +
            "AND r.statut IN ('EN_ATTENTE', 'ACTIVE')")
    int updateReservationsExpirees();
}