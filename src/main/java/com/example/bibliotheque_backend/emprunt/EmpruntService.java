package com.example.bibliotheque_backend.emprunt;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EmpruntService {

    // CRUD de base
    EmpruntDTO createEmprunt(EmpruntDTO empruntDTO);

    EmpruntDTO updateEmprunt(Long id, EmpruntDTO empruntDTO);

    EmpruntDTO getEmpruntById(Long id);

    Page<EmpruntDTO> getAllEmprunts(Pageable pageable);

    void deleteEmprunt(Long id);

    // Opérations métier
    EmpruntDTO emprunterLivre(Long livreId, Long membreId);

    EmpruntDTO retournerLivre(Long empruntId);

    EmpruntDTO retournerLivreAvecPenalite(Long empruntId, BigDecimal montantPaye);

    EmpruntDTO prolongerEmprunt(Long empruntId);

    // Recherches
    Page<EmpruntDTO> getEmpruntsByLivre(Long livreId, Pageable pageable);

    Page<EmpruntDTO> getEmpruntsByMembre(Long membreId, Pageable pageable);

    List<EmpruntDTO> getEmpruntsEnCoursByMembre(Long membreId);

    Page<EmpruntDTO> getEmpruntsEnCours(Pageable pageable);

    Page<EmpruntDTO> getEmpruntsEnRetard(Pageable pageable);

    Page<EmpruntDTO> getEmpruntsRetournes(Pageable pageable);

    List<EmpruntDTO> getEmpruntsARetournerAujourdhui();

    // Vérifications
    boolean isLivreDisponiblePourEmprunt(Long livreId);

    boolean isMembrePeutEmprunter(Long membreId);

    boolean isEmpruntProlongeable(Long empruntId);

    // Statistiques et calculs
    BigDecimal calculerPenalite(Long empruntId);

    BigDecimal calculerPenalite(LocalDate dateRetourPrevue, LocalDate dateRetourEffective);

    long countEmpruntsEnCours();

    long countEmpruntsEnRetard();

    long countEmpruntsRetournes();

    long countEmpruntsByPeriode(LocalDate debut, LocalDate fin);

    Map<String, Object> getStatistiquesEmprunts();

    List<Object[]> getTopLivresEmpruntes(int limit);

    List<Object[]> getTopMembresEmprunteurs(int limit);

    // Tâches planifiées
    int updateStatutsEnRetard();
}