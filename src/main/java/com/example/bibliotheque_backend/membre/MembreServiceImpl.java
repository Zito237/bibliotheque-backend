package com.example.bibliotheque_backend.membre;

import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.common.exception.NotFoundException;
import com.example.bibliotheque_backend.common.exception.ValidationException;
import com.example.bibliotheque_backend.common.util.DateUtil;
import com.example.bibliotheque_backend.emprunt.Emprunt;
import com.example.bibliotheque_backend.emprunt.EmpruntDTO;
import com.example.bibliotheque_backend.emprunt.EmpruntMapper;
import com.example.bibliotheque_backend.emprunt.EmpruntRepository;
import com.example.bibliotheque_backend.reservation.Reservation;
import com.example.bibliotheque_backend.reservation.ReservationDTO;
import com.example.bibliotheque_backend.reservation.ReservationMapper;
import com.example.bibliotheque_backend.reservation.ReservationRepository;
import com.example.bibliotheque_backend.membre.MembreMapper;
import com.example.bibliotheque_backend.membre.MembreService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class MembreServiceImpl implements MembreService {

    private final MembreRepository membreRepository;
    private final EmpruntRepository empruntRepository;
    private final ReservationRepository reservationRepository;
    private final MembreMapper membreMapper;
    private final EmpruntMapper empruntMapper;
    private final ReservationMapper reservationMapper;

    @Override
    public MembreDTO createMembre(MembreDTO membreDTO) {
        log.info("Création d'un nouveau membre: {} {}", membreDTO.getPrenom(), membreDTO.getNom());

        // Validation de l'unicité de l'email
        if (membreRepository.existsByEmail(membreDTO.getEmail())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("email", "Un membre avec cet email existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        // Validation de l'unicité du numéro
        if (membreRepository.existsByNumero(membreDTO.getNumero())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("numero", "Un membre avec ce numéro existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        Membre membre = membreMapper.toEntity(membreDTO);

        // Initialiser les valeurs par défaut
        if (membre.getDateInscription() == null) {
            membre.setDateInscription(LocalDate.now());
        }
        membre.setActif(true);
        membre.setPenalitesTotal(BigDecimal.ZERO);

        Membre savedMembre = membreRepository.save(membre);
        log.info("Membre créé avec succès, ID: {}, Numéro: {}", savedMembre.getId(), savedMembre.getNumero());

        return membreMapper.toDto(savedMembre);
    }

    @Override
    public MembreDTO updateMembre(Long id, MembreDTO membreDTO) {
        log.info("Mise à jour du membre ID: {}", id);

        Membre existingMembre = membreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membre", id));

        // Vérifier l'unicité de l'email si modifié
        if (!existingMembre.getEmail().equals(membreDTO.getEmail()) &&
                membreRepository.existsByEmail(membreDTO.getEmail())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("email", "Un membre avec cet email existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        // Vérifier l'unicité du numéro si modifié
        if (!existingMembre.getNumero().equals(membreDTO.getNumero()) &&
                membreRepository.existsByNumero(membreDTO.getNumero())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("numero", "Un membre avec ce numéro existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        membreMapper.updateEntity(existingMembre, membreDTO);

        // Ne pas modifier la date d'inscription
        if (membreDTO.getDateInscription() != null) {
            existingMembre.setDateInscription(membreDTO.getDateInscription());
        }

        Membre updatedMembre = membreRepository.save(existingMembre);
        log.info("Membre mis à jour avec succès, ID: {}", updatedMembre.getId());

        return membreMapper.toDto(updatedMembre);
    }

    @Override
    @Transactional(readOnly = true)
    public MembreDTO getMembreById(Long id) {
        log.debug("Recherche du membre ID: {}", id);
        Membre membre = membreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membre", id));
        return membreMapper.toDto(membre);
    }

    @Override
    @Transactional(readOnly = true)
    public MembreDTO getMembreByNumero(String numero) {
        log.debug("Recherche du membre avec numéro: {}", numero);
        Membre membre = membreRepository.findByNumero(numero)
                .orElseThrow(() -> new NotFoundException("Membre", "numéro", numero));
        return membreMapper.toDto(membre);
    }

    @Override
    @Transactional(readOnly = true)
    public MembreDTO getMembreByEmail(String email) {
        log.debug("Recherche du membre avec email: {}", email);
        Membre membre = membreRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Membre", "email", email));
        return membreMapper.toDto(membre);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> getAllMembres(Pageable pageable) {
        log.debug("Récupération de tous les membres, page: {}, taille: {}",
                pageable.getPageNumber(), pageable.getPageSize());
        return membreRepository.findAll(pageable)
                .map(membreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> searchMembres(String searchTerm, Pageable pageable) {
        log.debug("Recherche de membres avec le terme: {}", searchTerm);
        return membreRepository.searchMembres(searchTerm, pageable)
                .map(membreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> searchMembresAvancee(String nom, String prenom, String email,
                                                Boolean actif, Pageable pageable) {
        log.debug("Recherche avancée de membres");
        return membreRepository.searchMembresAvancee(nom, prenom, email, actif, pageable)
                .map(membreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> getMembresActifs(Pageable pageable) {
        log.debug("Récupération des membres actifs");
        return membreRepository.findByActif(true, pageable)
                .map(membreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> getMembresRecents(Pageable pageable) {
        log.debug("Récupération des membres récents");
        return membreRepository.findMembresRecents(pageable)
                .map(membreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<MembreDTO> getMembresAvecPenalites(Pageable pageable) {
        log.debug("Récupération des membres avec pénalités");
        return membreRepository.findMembresAvecPenalites(pageable)
                .map(membreMapper::toDto);
    }

    @Override
    public void deleteMembre(Long id) {
        log.info("Suppression du membre ID: {}", id);

        Membre membre = membreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membre", id));

        // Vérifier si le membre a des emprunts en cours
        if (membre.getNombreEmpruntsEnCours() > 0) {
            throw new BusinessException(
                    "Impossible de supprimer le membre car il a des emprunts en cours"
            );
        }

        // Vérifier si le membre a des réservations actives
        if (membre.getNombreReservationsActives() > 0) {
            throw new BusinessException(
                    "Impossible de supprimer le membre car il a des réservations actives"
            );
        }

        membreRepository.delete(membre);
        log.info("Membre supprimé avec succès, ID: {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpruntDTO> getHistoriqueEmprunts(Long membreId) {
        log.debug("Récupération de l'historique des emprunts du membre ID: {}", membreId);

        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));

        return membre.getEmprunts().stream()
                .map(empruntMapper::toDto)
                .sorted((e1, e2) -> e2.getDateEmprunt().compareTo(e1.getDateEmprunt()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpruntDTO> getEmpruntsEnCours(Long membreId) {
        log.debug("Récupération des emprunts en cours du membre ID: {}", membreId);

        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }

        return empruntRepository.findByMembreIdAndStatut(membreId, Emprunt.StatutEmprunt.EN_COURS)
                .stream()
                .map(empruntMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpruntDTO> getEmpruntsEnRetard(Long membreId) {
        log.debug("Récupération des emprunts en retard du membre ID: {}", membreId);

        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }

        return empruntRepository.findByMembreIdAndStatut(membreId, Emprunt.StatutEmprunt.EN_RETARD)
                .stream()
                .map(empruntMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReservationDTO> getReservationsActives(Long membreId) {
        log.debug("Récupération des réservations actives du membre ID: {}", membreId);

        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }

        return reservationRepository.findByMembreIdAndStatutIn(membreId,
                        List.of(Reservation.StatutReservation.ACTIVE, Reservation.StatutReservation.EN_ATTENTE))
                .stream()
                .map(reservationMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Double calculerPenalitesTotal(Long membreId) {
        log.debug("Calcul des pénalités totales du membre ID: {}", membreId);

        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));

        // Recalculer les pénalités en fonction des emprunts en retard
        double penalitesRecalculees = membre.getEmprunts().stream()
                .filter(e -> e.getStatut() == Emprunt.StatutEmprunt.EN_RETARD)
                .mapToDouble(e -> {
                    long joursRetard = DateUtil.calculateDaysOverdue(
                            e.getDateRetourPrevue(),
                            LocalDate.now()
                    );
                    return joursRetard > 0 ? joursRetard * DateUtil.DAILY_PENALTY_RATE : 0;
                })
                .sum();

        return penalitesRecalculees;
    }

    @Override
    public Double payerPenalites(Long membreId, Double montant) {
        log.info("Paiement de pénalités pour le membre ID: {}, montant: {}", membreId, montant);

        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));

        if (montant <= 0) {
            throw new ValidationException("Le montant doit être positif");
        }

        BigDecimal montantBD = BigDecimal.valueOf(montant);
        if (montantBD.compareTo(membre.getPenalitesTotal()) > 0) {
            throw new BusinessException(
                    String.format("Montant supérieur aux pénalités dues (%.2f€)", membre.getPenalitesTotal())
            );
        }

        membre.payerPenalites(montantBD);
        membreRepository.save(membre);

        log.info("Paiement effectué. Nouveau total des pénalités: {}", membre.getPenalitesTotal());

        return membre.getPenalitesTotal().doubleValue();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalMembres() {
        return membreRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countMembresActifs() {
        return membreRepository.countMembresActifs();
    }

    @Override
    @Transactional(readOnly = true)
    public long countNouveauxMembres(LocalDate debut, LocalDate fin) {
        return membreRepository.findMembresInscritsEntre(debut, fin).size();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkEmailUnique(String email, Long excludeId) {
        return membreRepository.findByEmail(email)
                .map(membre -> excludeId != null && membre.getId().equals(excludeId))
                .orElse(true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkNumeroUnique(String numero, Long excludeId) {
        return membreRepository.findByNumero(numero)
                .map(membre -> excludeId != null && membre.getId().equals(excludeId))
                .orElse(true);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean checkPeutEmprunter(Long membreId) {
        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));
        return membre.peutEmprunter();
    }

    @Override
    public MembreDTO activerMembre(Long id) {
        log.info("Activation du membre ID: {}", id);

        Membre membre = membreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membre", id));

        membre.setActif(true);
        Membre updatedMembre = membreRepository.save(membre);

        log.info("Membre activé avec succès, ID: {}", id);
        return membreMapper.toDto(updatedMembre);
    }

    @Override
    public MembreDTO desactiverMembre(Long id) {
        log.info("Désactivation du membre ID: {}", id);

        Membre membre = membreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Membre", id));

        // Vérifier si le membre a des emprunts en cours
        if (membre.getNombreEmpruntsEnCours() > 0) {
            throw new BusinessException(
                    "Impossible de désactiver le membre car il a des emprunts en cours"
            );
        }

        membre.setActif(false);
        Membre updatedMembre = membreRepository.save(membre);

        log.info("Membre désactivé avec succès, ID: {}", id);
        return membreMapper.toDto(updatedMembre);
    }
}