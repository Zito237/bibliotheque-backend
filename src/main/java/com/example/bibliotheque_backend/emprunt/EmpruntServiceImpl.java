package com.example.bibliotheque_backend.emprunt;

import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.common.exception.NotFoundException;
import com.example.bibliotheque_backend.common.exception.ValidationException;
import com.example.bibliotheque_backend.common.util.DateUtil;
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
public class EmpruntServiceImpl implements EmpruntService {

    private final EmpruntRepository empruntRepository;
    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;
    private final EmpruntMapper empruntMapper;

    private static final int DUREE_EMPRUNT_JOURS = 21; // Durée standard d'un emprunt
    private static final int LIMITE_EMPRUNTS_PAR_MEMBRE = 5; // Maximum d'emprunts actifs par membre
    private static final double PENALITE_PAR_JOUR = 0.50; // Pénalité par jour de retard

    @Override
    public EmpruntDTO createEmprunt(EmpruntDTO empruntDTO) {
        log.info("Création d'un nouvel emprunt");

        // Récupérer le livre et le membre
        Livre livre = livreRepository.findById(empruntDTO.getLivreId())
                .orElseThrow(() -> new NotFoundException("Livre", empruntDTO.getLivreId()));

        Membre membre = membreRepository.findById(empruntDTO.getMembreId())
                .orElseThrow(() -> new NotFoundException("Membre", empruntDTO.getMembreId()));

        // Vérifications métier
        if (!livre.getDisponible()) {
            throw new BusinessException("Ce livre n'est pas disponible pour l'emprunt");
        }

        if (!membre.getActif()) {
            throw new BusinessException("Le membre est inactif et ne peut pas emprunter");
        }

        // Vérifier la limite d'emprunts
        long empruntsActifs = empruntRepository.countEmpruntsEnCoursByMembre(membre.getId());
        if (empruntsActifs >= LIMITE_EMPRUNTS_PAR_MEMBRE) {
            throw new BusinessException(
                    String.format("Le membre a déjà atteint la limite de %d emprunts actifs",
                            LIMITE_EMPRUNTS_PAR_MEMBRE)
            );
        }

        // Créer l'emprunt
        Emprunt emprunt = Emprunt.builder()
                .livre(livre)
                .membre(membre)
                .dateEmprunt(LocalDate.now())
                .dateRetourPrevue(LocalDate.now().plusDays(DUREE_EMPRUNT_JOURS))
                .statut(Emprunt.StatutEmprunt.EN_COURS)
                .prolonge(false)
                .build();

        // Marquer le livre comme indisponible
        livre.setDisponible(false);
        livreRepository.save(livre);

        Emprunt savedEmprunt = empruntRepository.save(emprunt);
        log.info("Emprunt créé avec succès, ID: {}", savedEmprunt.getId());

        return empruntMapper.toDto(savedEmprunt);
    }

    @Override
    public EmpruntDTO emprunterLivre(Long livreId, Long membreId) {
        EmpruntDTO empruntDTO = EmpruntDTO.builder()
                .livreId(livreId)
                .membreId(membreId)
                .build();

        return createEmprunt(empruntDTO);
    }

    @Override
    public EmpruntDTO retournerLivre(Long empruntId) {
        log.info("Retour d'un emprunt, ID: {}", empruntId);

        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new NotFoundException("Emprunt", empruntId));

        if (emprunt.getStatut() != Emprunt.StatutEmprunt.EN_COURS) {
            throw new BusinessException("Cet emprunt n'est pas en cours");
        }

        // Calculer la pénalité si en retard
        LocalDate dateRetourEffective = LocalDate.now();
        emprunt.setDateRetourEffective(dateRetourEffective);

        if (emprunt.getDateRetourPrevue().isBefore(dateRetourEffective)) {
            BigDecimal penalite = calculerPenalite(emprunt.getDateRetourPrevue(), dateRetourEffective);
            emprunt.setPenalite(penalite);
        }

        emprunt.setStatut(Emprunt.StatutEmprunt.RETOURNE);

        // Marquer le livre comme disponible
        emprunt.getLivre().setDisponible(true);
        livreRepository.save(emprunt.getLivre());

        Emprunt savedEmprunt = empruntRepository.save(emprunt);
        log.info("Emprunt retourné avec succès, ID: {}", empruntId);

        return empruntMapper.toDto(savedEmprunt);
    }

    @Override
    public EmpruntDTO retournerLivreAvecPenalite(Long empruntId, BigDecimal montantPaye) {
        EmpruntDTO emprunt = retournerLivre(empruntId);

        if (montantPaye != null && montantPaye.compareTo(BigDecimal.ZERO) > 0) {
            // Ici, on pourrait implémenter la logique de paiement des pénalités
            // Pour l'instant, on se contente de logguer
            log.info("Paiement de {}€ pour l'emprunt {}", montantPaye, empruntId);
        }

        return emprunt;
    }

    @Override
    public EmpruntDTO prolongerEmprunt(Long empruntId) {
        log.info("Prolongation d'un emprunt, ID: {}", empruntId);

        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new NotFoundException("Emprunt", empruntId));

        if (emprunt.getStatut() != Emprunt.StatutEmprunt.EN_COURS) {
            throw new BusinessException("Cet emprunt n'est pas en cours");
        }

        if (emprunt.getProlonge()) {
            throw new BusinessException("Cet emprunt a déjà été prolongé");
        }

        if (emprunt.getDateRetourPrevue().isBefore(LocalDate.now())) {
            throw new BusinessException("Impossible de prolonger un emprunt en retard");
        }

        // Prolonger de 14 jours supplémentaires
        emprunt.setDateRetourPrevue(emprunt.getDateRetourPrevue().plusDays(14));
        emprunt.setProlonge(true);

        Emprunt savedEmprunt = empruntRepository.save(emprunt);
        log.info("Emprunt prolongé avec succès, ID: {}", empruntId);

        return empruntMapper.toDto(savedEmprunt);
    }

    @Override
    public EmpruntDTO getEmpruntById(Long id) {
        log.debug("Recherche d'un emprunt, ID: {}", id);
        Emprunt emprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emprunt", id));
        return empruntMapper.toDto(emprunt);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getAllEmprunts(Pageable pageable) {
        log.debug("Récupération de tous les emprunts");
        return empruntRepository.findAll(pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    public EmpruntDTO updateEmprunt(Long id, EmpruntDTO empruntDTO) {
        log.info("Mise à jour d'un emprunt, ID: {}", id);

        Emprunt existingEmprunt = empruntRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Emprunt", id));

        // Seules certaines modifications sont autorisées
        if (empruntDTO.getDateRetourEffective() != null) {
            existingEmprunt.setDateRetourEffective(empruntDTO.getDateRetourEffective());
        }

        if (empruntDTO.getPenalite() != null) {
            existingEmprunt.setPenalite(empruntDTO.getPenalite());
        }

        Emprunt updatedEmprunt = empruntRepository.save(existingEmprunt);
        return empruntMapper.toDto(updatedEmprunt);
    }

    @Override
    public void deleteEmprunt(Long id) {
        log.info("Suppression d'un emprunt, ID: {}", id);

        if (!empruntRepository.existsById(id)) {
            throw new NotFoundException("Emprunt", id);
        }

        empruntRepository.deleteById(id);
        log.info("Emprunt supprimé avec succès");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getEmpruntsByLivre(Long livreId, Pageable pageable) {
        if (!livreRepository.existsById(livreId)) {
            throw new NotFoundException("Livre", livreId);
        }
        return empruntRepository.findByLivreId(livreId, pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getEmpruntsByMembre(Long membreId, Pageable pageable) {
        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }
        return empruntRepository.findByMembreId(membreId, pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpruntDTO> getEmpruntsEnCoursByMembre(Long membreId) {
        if (!membreRepository.existsById(membreId)) {
            throw new NotFoundException("Membre", membreId);
        }
        return empruntRepository
                .findByMembreIdAndStatut(membreId, Emprunt.StatutEmprunt.EN_COURS)
                .stream()
                .map(empruntMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getEmpruntsEnCours(Pageable pageable) {
        return empruntRepository.findByStatut(Emprunt.StatutEmprunt.EN_COURS, pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getEmpruntsEnRetard(Pageable pageable) {
        return empruntRepository.findAllEmpruntsEnRetard(pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmpruntDTO> getEmpruntsRetournes(Pageable pageable) {
        return empruntRepository.findByStatut(Emprunt.StatutEmprunt.RETOURNE, pageable)
                .map(empruntMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpruntDTO> getEmpruntsARetournerAujourdhui() {
        return empruntRepository.findEmpruntsARetournerAujourdhui()
                .stream()
                .map(empruntMapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLivreDisponiblePourEmprunt(Long livreId) {
        Livre livre = livreRepository.findById(livreId)
                .orElseThrow(() -> new NotFoundException("Livre", livreId));
        return livre.getDisponible();
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isMembrePeutEmprunter(Long membreId) {
        Membre membre = membreRepository.findById(membreId)
                .orElseThrow(() -> new NotFoundException("Membre", membreId));

        if (!membre.getActif()) {
            return false;
        }

        long empruntsActifs = empruntRepository.countEmpruntsEnCoursByMembre(membreId);
        return empruntsActifs < LIMITE_EMPRUNTS_PAR_MEMBRE;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isEmpruntProlongeable(Long empruntId) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new NotFoundException("Emprunt", empruntId));

        return emprunt.getStatut() == Emprunt.StatutEmprunt.EN_COURS &&
                !emprunt.getProlonge() &&
                !emprunt.getDateRetourPrevue().isBefore(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculerPenalite(Long empruntId) {
        Emprunt emprunt = empruntRepository.findById(empruntId)
                .orElseThrow(() -> new NotFoundException("Emprunt", empruntId));

        if (emprunt.getDateRetourEffective() != null) {
            return calculerPenalite(emprunt.getDateRetourPrevue(), emprunt.getDateRetourEffective());
        } else if (emprunt.getDateRetourPrevue().isBefore(LocalDate.now())) {
            return calculerPenalite(emprunt.getDateRetourPrevue(), LocalDate.now());
        }

        return BigDecimal.ZERO;
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculerPenalite(LocalDate dateRetourPrevue, LocalDate dateRetourEffective) {
        if (dateRetourPrevue.isAfter(dateRetourEffective)) {
            return BigDecimal.ZERO;
        }

        long joursDeRetard = dateRetourPrevue.until(dateRetourEffective).getDays();
        return BigDecimal.valueOf(joursDeRetard).multiply(BigDecimal.valueOf(PENALITE_PAR_JOUR));
    }

    @Override
    @Transactional(readOnly = true)
    public long countEmpruntsEnCours() {
        return empruntRepository.countByStatut(Emprunt.StatutEmprunt.EN_COURS);
    }

    @Override
    @Transactional(readOnly = true)
    public long countEmpruntsEnRetard() {
        return empruntRepository.countEmpruntsEnRetard();
    }

    @Override
    @Transactional(readOnly = true)
    public long countEmpruntsRetournes() {
        return empruntRepository.countByStatut(Emprunt.StatutEmprunt.RETOURNE);
    }

    @Override
    @Transactional(readOnly = true)
    public long countEmpruntsByPeriode(LocalDate debut, LocalDate fin) {
        return empruntRepository.countByDateEmpruntBetween(debut, fin);
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, Object> getStatistiquesEmprunts() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalEmprunts", empruntRepository.count());
        stats.put("empruntsEnCours", countEmpruntsEnCours());
        stats.put("empruntsEnRetard", countEmpruntsEnRetard());
        stats.put("empruntsRetournes", countEmpruntsRetournes());

        // Taux de retour à temps
        long totalRetournes = (long) stats.get("empruntsRetournes");
        long total = (long) stats.get("totalEmprunts");
        double tauxRetourATemps = total > 0 ? (double) (totalRetournes - (long) stats.get("empruntsEnRetard")) / total * 100 : 0;
        stats.put("tauxRetourATemps", Math.round(tauxRetourATemps * 100.0) / 100.0);

        return stats;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopLivresEmpruntes(int limit) {
        return empruntRepository.findTopLivresEmpruntes(PageRequest.of(0, limit));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getTopMembresEmprunteurs(int limit) {
        return empruntRepository.findTopMembresEmprunteurs(PageRequest.of(0, limit));
    }

    @Override
    @Scheduled(cron = "0 0 0 * * *") // Tous les jours à minuit
    @Transactional
    public int updateStatutsEnRetard() {
        log.info("Mise à jour automatique des statuts en retard");
        int updatedCount = empruntRepository.updateStatutsEnRetard();
        log.info("{} emprunts marqués comme en retard", updatedCount);
        return updatedCount;
    }
}
