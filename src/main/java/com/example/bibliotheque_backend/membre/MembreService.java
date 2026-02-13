package com.example.bibliotheque_backend.membre;

import com.example.bibliotheque_backend.emprunt.EmpruntDTO;
import com.example.bibliotheque_backend.membre.MembreDTO;
import com.example.bibliotheque_backend.reservation.ReservationDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface MembreService {

    // CRUD de base
    MembreDTO createMembre(MembreDTO membreDTO);

    MembreDTO updateMembre(Long id, MembreDTO membreDTO);

    MembreDTO getMembreById(Long id);

    MembreDTO getMembreByNumero(String numero);

    MembreDTO getMembreByEmail(String email);

    Page<MembreDTO> getAllMembres(Pageable pageable);

    Page<MembreDTO> searchMembres(String searchTerm, Pageable pageable);

    Page<MembreDTO> searchMembresAvancee(String nom, String prenom, String email, Boolean actif, Pageable pageable);

    Page<MembreDTO> getMembresActifs(Pageable pageable);

    Page<MembreDTO> getMembresRecents(Pageable pageable);

    Page<MembreDTO> getMembresAvecPenalites(Pageable pageable);

    void deleteMembre(Long id);

    // Gestion des emprunts et historique
    List<EmpruntDTO> getHistoriqueEmprunts(Long membreId);

    List<EmpruntDTO> getEmpruntsEnCours(Long membreId);

    List<EmpruntDTO> getEmpruntsEnRetard(Long membreId);

    // Gestion des réservations
    List<ReservationDTO> getReservationsActives(Long membreId);

    // Pénalités
    Double calculerPenalitesTotal(Long membreId);

    Double payerPenalites(Long membreId, Double montant);

    // Statistiques
    long countTotalMembres();

    long countMembresActifs();

    long countNouveauxMembres(LocalDate debut, LocalDate fin);

    // Validation
    boolean checkEmailUnique(String email, Long excludeId);

    boolean checkNumeroUnique(String numero, Long excludeId);

    boolean checkPeutEmprunter(Long membreId);

    // Activation/Désactivation
    MembreDTO activerMembre(Long id);

    MembreDTO desactiverMembre(Long id);
}