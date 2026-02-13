package com.example.bibliotheque_backend.reservation;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface ReservationService {

    // CRUD de base
    ReservationDTO createReservation(ReservationDTO reservationDTO);

    ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO);

    ReservationDTO getReservationById(Long id);

    Page<ReservationDTO> getAllReservations(Pageable pageable);

    void deleteReservation(Long id);

    // Opérations métier
    ReservationDTO reserverLivre(Long livreId, Long membreId);

    ReservationDTO annulerReservation(Long reservationId);

    ReservationDTO notifierDisponibilite(Long reservationId);

    ReservationDTO convertirEnEmprunt(Long reservationId);

    // Recherches
    Page<ReservationDTO> getReservationsByLivre(Long livreId, Pageable pageable);

    List<ReservationDTO> getReservationsActivesByLivre(Long livreId);

    Page<ReservationDTO> getReservationsByMembre(Long membreId, Pageable pageable);

    List<ReservationDTO> getReservationsActivesByMembre(Long membreId);

    Page<ReservationDTO> getReservationsByStatut(Reservation.StatutReservation statut, Pageable pageable);

    Page<ReservationDTO> getReservationsActives(Pageable pageable);

    List<ReservationDTO> getReservationsANotifier();

    List<ReservationDTO> getReservationsExpirees();

    // Gestion de la file d'attente
    Integer getPositionDansFileAttente(Long livreId, Long membreId);

    List<ReservationDTO> getFileAttenteByLivre(Long livreId);

    void recalculerPositions(Long livreId);

    // Vérifications
    boolean isLivreReservable(Long livreId);

    boolean isMembrePeutReserver(Long membreId);

    boolean isReservationActive(Long reservationId);

    boolean isReservationExpiree(Long reservationId);

    // Statistiques
    long countTotalReservations();

    long countReservationsActives();

    long countReservationsEnAttente();

    long countReservationsByPeriode(LocalDate debut, LocalDate fin);

    Map<String, Object> getStatistiquesReservations();

    List<Object[]> getTopLivresReserves(int limit);

    List<Object[]> getTopMembresReserveurs(int limit);

    // Tâches planifiées
    int updateReservationsExpirees();

    int processNotificationsAutomatiques();
}