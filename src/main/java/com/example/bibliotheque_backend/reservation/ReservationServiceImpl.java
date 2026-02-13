package com.example.bibliotheque_backend.reservation;

import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.common.exception.NotFoundException;
import com.example.bibliotheque_backend.common.exception.ValidationException;
import com.example.bibliotheque_backend.common.util.DateUtil;
import com.example.bibliotheque_backend.emprunt.EmpruntService;
import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.livre.LivreRepository;
import com.example.bibliotheque_backend.membre.Membre;
import com.example.bibliotheque_backend.membre.MembreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class ReservationServiceImpl implements ReservationService {

    private final ReservationRepository reservationRepository;
    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;
    private final EmpruntService empruntService;
    private final ReservationMapper reservationMapper;

    private static final int DUREE_RESERVATION_JOURS = 7; // Délai pour venir chercher le livre
    private static final int LIMITE_RESERVATIONS_PAR_MEMBRE = 3; // Maximum de réservations actives par membre

    @Override
    public ReservationDTO createReservation(ReservationDTO reservationDTO) {
        log.info("Création d'une nouvelle réservation");

        // Récupérer le livre et le membre
        Livre livre = livreRepository.findById(reservationDTO.getLivreId())
                .orElseThrow(() -> new NotFoundException("Livre", reservationDTO.getLivreId()));

        Membre membre = membreRepository.findById(reservationDTO.getMembreId())
                .orElseThrow(() -> new NotFoundException("Membre", reservationDTO.getMembreId()));

        // Vérifier si le livre est déjà disponible (dans ce cas, il faut emprunter directement)
        if (livre.getDisponible()) {
            throw new BusinessException(
                    "Ce livre est actuellement disponible. Veuillez l'emprunter directement."
            );
        }

        // Vérifier si le membre peut réserver
        if (!membre.getActif()) {
            throw new BusinessException("Le membre est inactif et ne peut pas faire de réservation");
        }

        // Vérifier la limite de réservations
        long reservationsActives = reservationRepository
                .findByMembreIdAndStatutIn(membre.getId(),
                        List.of(Reservation.StatutReservation.EN_ATTENTE, Reservation.StatutReservation.ACTIVE))
                .size();

        if (reservationsActives >= LIMITE_RESERVATIONS_PAR_MEMBRE) {
            throw new BusinessException(
                    String.format("Le membre a déjà atteint la limite de %d réservations actives",
                            LIMITE_RESERVATIONS_PAR_MEMBRE)
            );
        }

        // Vérifier si le membre a déjà une réservation active pour ce livre
        if (reservationRepository.existsReservationActive(livre.getId(), membre.getId())) {
            throw new BusinessException("Ce membre a déjà une réservation active pour ce livre");
        }

        // Compter les réservations en attente pour déterminer la position
        long nbReservationsEnAttente = reservationRepository.countReservationsEnAttente(livre.getId());
        int position = (int) nbReservationsEnAttente + 1;

        // Créer la réservation
        Reservation reservation = Reservation.builder()
                .livre(livre)
                .membre(membre)
                .dateReservation(LocalDate.now())
                .dateExpiration(LocalDate.now().plusDays(DUREE_RESERVATION_JOURS))
                .statut(Reservation.StatutReservation.EN_ATTENTE)
                .position(position)
                .build();

        Reservation savedReservation = reservationRepository.save(reservation);
        log.info("Réservation créée avec succès, ID: {}, Position: {}",
                savedReservation.getId(), savedReservation.getPosition());

        return reservationMapper.toDto(savedReservation);
    }

    @Override
    public ReservationDTO reserverLivre(Long livreId, Long membreId) {
        ReservationDTO reservationDTO = ReservationDTO.builder()
                .livreId(livreId)
                .membreId(membreId)
                .build();

        return createReservation(reservationDTO);
    }

    @Override
    public ReservationDTO annulerReservation(Long reservationId) {
        log.info("Annulation de la réservation ID: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation", reservationId));

        if (reservation.getStatut() == Reservation.StatutReservation.TERMINEE) {
            throw new BusinessException("Impossible d'annuler une réservation déjà terminée");
        }

        if (reservation.getStatut() == Reservation.StatutReservation.ANNULEE) {
            throw new BusinessException("Cette réservation est déjà annulée");
        }

        if (reservation.getStatut() == Reservation.StatutReservation.EXPIREE) {
            throw new BusinessException("Cette réservation a déjà expiré");
        }

        // Marquer comme annulée
        reservation.setStatut(Reservation.StatutReservation.ANNULEE);
        reservationRepository.save(reservation);

        // Recalculer les positions dans la file d'attente
        recalculerPositions(reservation.getLivre().getId());

        log.info("Réservation annulée avec succès, ID: {}", reservationId);

        return reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationDTO notifierDisponibilite(Long reservationId) {
        log.info("Notification de disponibilité pour la réservation ID: {}", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation", reservationId));

        if (!reservation.peutEtreNotifiee()) {
            if (reservation.getStatut() != Reservation.StatutReservation.ACTIVE) {
                throw new BusinessException("Cette réservation n'est pas active");
            }
            if (reservation.getDateNotification() != null) {
                throw new BusinessException("Cette réservation a déjà été notifiée");
            }
            if (!reservation.getLivre().getDisponible()) {
                throw new BusinessException("Le livre n'est pas encore disponible");
            }
        }

        // Marquer comme notifiée
        reservation.setDateNotification(LocalDate.now());
        reservationRepository.save(reservation);

        log.info("Notification envoyée avec succès pour la réservation ID: {}", reservationId);

        return reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationDTO convertirEnEmprunt(Long reservationId) {
        log.info("Conversion de la réservation ID: {} en emprunt", reservationId);

        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation", reservationId));

        if (!reservation.peutEtreEmpruntee()) {
            if (reservation.getStatut() != Reservation.StatutReservation.ACTIVE) {
                throw new BusinessException("Cette réservation n'est pas active");
            }
            if (!reservation.getLivre().getDisponible()) {
                throw new BusinessException("Le livre n'est pas disponible");
            }
            if (reservation.getDateExpiration().isBefore(LocalDate.now())) {
                throw new BusinessException("Cette réservation a expiré");
            }
        }

        // Créer l'emprunt
        empruntService.emprunterLivre(reservation.getLivre().getId(), reservation.getMembre().getId());

        // Marquer la réservation comme terminée
        reservation.setStatut(Reservation.StatutReservation.TERMINEE);
        reservationRepository.save(reservation);

        // Recalculer les positions dans la file d'attente
        recalculerPositions(reservation.getLivre().getId());

        log.info("Réservation convertie en emprunt avec succès, ID: {}", reservationId);

        return reservationMapper.toDto(reservation);
    }

    @Override
    public ReservationDTO getReservationById(Long id) {
        log.debug("Recherche de la réservation ID: {}", id);
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation", id));
        return reservationMapper.toDto(reservation);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getAllReservations(Pageable pageable) {
        log.debug("Récupération de toutes les réservations");
        return reservationRepository.findAll(pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    public ReservationDTO updateReservation(Long id, ReservationDTO reservationDTO) {
        log.info("Mise à jour de la réservation ID: {}", id);

        Reservation existingReservation = reservationRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Réservation", id));

        // Seules certaines modifications sont autorisées
        if (reservationDTO.getDateNotification() != null) {
            existingReservation.setDateNotification(reservationDTO.getDateNotification());
        }

        if (reservationDTO.getStatut() != null) {
            existingReservation.setStatut(reservationDTO.getStatut());
        }

        Reservation updatedReservation = reservationRepository.save(existingReservation);
        return reservationMapper.toDto(updatedReservation);
    }

    @Override
    public void deleteReservation(Long id) {
        log.info("Suppression de la réservation ID: {}", id);

        if (!reservationRepository.existsById(id)) {
            throw new NotFoundException("Réservation", id);
        }

        reservationRepository.deleteById(id);
        log.info("Réservation supprimée avec succès");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsByLivre(Long livreId, Pageable pageable) {
        if (!livreRepository.existsById(livreId)) {
            throw new NotFoundException("Livre", livreId);
        }
        return reservationRepository.findByLivreId(livreId, pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsActivesByLivre(Long livreId) {
        if (!livreRepository.existsById(livreId)) {
            throw new NotFoundException("Livre", livreId);
        }
        return reservationRepository
                .findByLivreIdAndStatutIn(livreId,
                        List.of(Reservation.StatutReservation.EN_ATTENTE, Reservation.StatutReservation.ACTIVE))
                .stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsByMembre(Long membreId, Pageable pageable) {
        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }
        return reservationRepository.findByMembreId(membreId, pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsActivesByMembre(Long membreId) {
        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }
        return reservationRepository
                .findByMembreIdAndStatutIn(membreId,
                        List.of(Reservation.StatutReservation.EN_ATTENTE, Reservation.StatutReservation.ACTIVE))
                .stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsByStatut(Reservation.StatutReservation statut, Pageable pageable) {
        return reservationRepository.findByStatut(statut, pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReservationDTO> getReservationsActives(Pageable pageable) {
        return reservationRepository.findAllReservationsActives(pageable)
                .map(reservationMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsANotifier() {
        return reservationRepository.findReservationsANotifier()
                .stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsExpirees() {
        return reservationRepository.findReservationsExpirees()
                .stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getPositionDansFileAttente(Long livreId, Long membreId) {
        List<ReservationDTO> fileAttente = getFileAttenteByLivre(livreId);

        for (int i = 0; i < fileAttente.size(); i++) {
            if (fileAttente.get(i).getMembreId().equals(membreId)) {
                return i + 1;
            }
        }

        return null; // Pas dans la file d'attente
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getFileAttenteByLivre(Long livreId) {
        return reservationRepository
                .findByLivreIdAndStatutIn(livreId, List.of(Reservation.StatutReservation.EN_ATTENTE))
                .stream()
                .sorted((r1, r2) -> r1.getDateReservation().compareTo(r2.getDateReservation()))
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void recalculerPositions(Long livreId) {
        log.info("Recalcul des positions dans la file d'attente pour le livre ID: {}", livreId);

        List<Reservation> reservationsEnAttente = reservationRepository
                .findByLivreIdAndStatutIn(livreId, List.of(Reservation.StatutReservation.EN_ATTENTE));

        // Trier par date de réservation
        reservationsEnAttente.sort((r1, r2) -> r1.getDateReservation().compareTo(r2.getDateReservation()));

        int position = 1;
        for (Reservation reservation : reservationsEnAttente) {
            reservation.setPosition(position++);
            reservationRepository.save(reservation);
        }

        log.info("Positions recalculées pour {} réservations", reservationsEnAttente.size());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLivreReservable(Long livreId) {
        Livre livre = livreRepository.findById(livreId)
                .orElseThrow(() -> new NotFoundException("Livre", livreId));

        // Un livre est réservable s'il n'est PAS disponible
        return !livre.getDisponible();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMembrePeutReserver(Long membreId) {
        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));

        if (!membre.getActif()) {
            return false;
        }

        long reservationsActives = reservationRepository
                .findByMembreIdAndStatutIn(membreId,
                        List.of(Reservation.StatutReservation.EN_ATTENTE, Reservation.StatutReservation.ACTIVE))
                .size();

        return reservationsActives < LIMITE_RESERVATIONS_PAR_MEMBRE;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReservationActive(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation", reservationId));

        return reservation.getStatut() == Reservation.StatutReservation.EN_ATTENTE ||
                reservation.getStatut() == Reservation.StatutReservation.ACTIVE;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isReservationExpiree(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new NotFoundException("Réservation", reservationId));

        return reservation.isExpiree();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalReservations() {
        return reservationRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countReservationsActives() {
        return reservationRepository.findAllReservationsActives().size();
    }

    @Override
    @Transactional(readOnly = true)
    public long countReservationsEnAttente() {
        return reservationRepository.findByStatut(Reservation.StatutReservation.EN_ATTENTE).size();
    }

    @Override
    @Transactional(readOnly = true)
    public long countReservationsByPeriode(LocalDate debut, LocalDate fin) {
        return reservationRepository.countByDateReservationBetween(debut, fin);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistiquesReservations() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalReservations", reservationRepository.count());
        stats.put("reservationsEnAttente", countReservationsEnAttente());
        stats.put("reservationsActives", countReservationsActives());
        stats.put("reservationsTerminees",
                reservationRepository.findByStatut(Reservation.StatutReservation.TERMINEE).size());
        stats.put("reservationsAnnulees",
                reservationRepository.findByStatut(Reservation.StatutReservation.ANNULEE).size());
        stats.put("reservationsExpirees",
                reservationRepository.findByStatut(Reservation.StatutReservation.EXPIREE).size());

        // Taux de conversion
        long totalTerminees = (long) stats.get("reservationsTerminees");
        long total = (long) stats.get("totalReservations");
        double tauxConversion = total > 0 ? (double) totalTerminees / total * 100 : 0;
        stats.put("tauxConversion", Math.round(tauxConversion * 100.0) / 100.0);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopLivresReserves(int limit) {
        return reservationRepository.findTopLivresReserves(PageRequest.of(0, limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopMembresReserveurs(int limit) {
        return reservationRepository.findTopMembresReserveurs(PageRequest.of(0, limit));
    }

    @Override
    @Scheduled(cron = "0 0 0 * * *") // Tous les jours à minuit
    @Transactional
    public int updateReservationsExpirees() {
        log.info("Mise à jour automatique des réservations expirées");
        int updatedCount = reservationRepository.updateReservationsExpirees();
        log.info("{} réservations marquées comme expirées", updatedCount);
        return updatedCount;
    }

    @Override
    @Scheduled(cron = "0 0 8 * * *") // Tous les jours à 8h00
    @Transactional
    public int processNotificationsAutomatiques() {
        log.info("Traitement automatique des notifications de disponibilité");

        List<Reservation> reservationsANotifier = reservationRepository.findReservationsANotifier();
        int count = 0;

        for (Reservation reservation : reservationsANotifier) {
            try {
                // Activer la réservation (passer de EN_ATTENTE à ACTIVE)
                reservation.setStatut(Reservation.StatutReservation.ACTIVE);
                reservation.setDateExpiration(LocalDate.now().plusDays(DUREE_RESERVATION_JOURS));
                reservationRepository.save(reservation);

                // Envoyer notification (simulée)
                log.info("Notification envoyée au membre {} pour le livre {}",
                        reservation.getMembre().getEmail(),
                        reservation.getLivre().getTitre());

                count++;
            } catch (Exception e) {
                log.error("Erreur lors de la notification pour la réservation {}", reservation.getId(), e);
            }
        }

        log.info("{} notifications de disponibilité traitées", count);
        return count;
    }
}