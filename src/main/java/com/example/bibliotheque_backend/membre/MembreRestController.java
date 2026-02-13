package com.example.bibliotheque_backend.membre;

import com.example.bibliotheque_backend.emprunt.EmpruntDTO;
import com.example.bibliotheque_backend.reservation.ReservationDTO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/membres")
@RequiredArgsConstructor
@Tag(name = "Membres", description = "API de gestion des membres")
@CrossOrigin(origins = "http://localhost:3000")
public class MembreRestController {

    private final MembreService membreService;

    // ==============================
    // ENDPOINTS CRUD DE BASE
    // ==============================

    @GetMapping
    @Operation(summary = "Récupérer tous les membres",
            description = "Retourne une liste paginée de tous les membres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content)
    })
    public ResponseEntity<Page<MembreDTO>> getAllMembres(
            @PageableDefault(size = 10, sort = "nom", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(membreService.getAllMembres(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un membre par son ID")
    public ResponseEntity<MembreDTO> getMembreById(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.getMembreById(id));
    }

    @GetMapping("/numero/{numero}")
    @Operation(summary = "Récupérer un membre par son numéro")
    public ResponseEntity<MembreDTO> getMembreByNumero(@PathVariable String numero) {
        return ResponseEntity.ok(membreService.getMembreByNumero(numero));
    }

    @GetMapping("/email/{email}")
    @Operation(summary = "Récupérer un membre par son email")
    public ResponseEntity<MembreDTO> getMembreByEmail(@PathVariable String email) {
        return ResponseEntity.ok(membreService.getMembreByEmail(email));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Membre créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content),
            @ApiResponse(responseCode = "409", description = "Email ou numéro déjà existant", content = @Content)
    })
    public ResponseEntity<MembreDTO> createMembre(@Valid @RequestBody MembreDTO membreDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(membreService.createMembre(membreDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un membre")
    public ResponseEntity<MembreDTO> updateMembre(@PathVariable Long id, @Valid @RequestBody MembreDTO membreDTO) {
        return ResponseEntity.ok(membreService.updateMembre(id, membreDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un membre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Membre supprimé avec succès"),
            @ApiResponse(responseCode = "409", description = "Membre a des emprunts en cours", content = @Content)
    })
    public ResponseEntity<Void> deleteMembre(@PathVariable Long id) {
        membreService.deleteMembre(id);
        return ResponseEntity.noContent().build();
    }

    // ==============================
    // ENDPOINTS DE RECHERCHE
    // ==============================

    @GetMapping("/search")
    @Operation(summary = "Rechercher des membres")
    public ResponseEntity<Page<MembreDTO>> searchMembres(
            @RequestParam(required = false) String nom,
            @RequestParam(required = false) String prenom,
            @RequestParam(required = false) String email,
            @RequestParam(required = false) Boolean actif,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10) Pageable pageable) {

        if (q != null && !q.isEmpty()) {
            return ResponseEntity.ok(membreService.searchMembres(q, pageable));
        }

        return ResponseEntity.ok(membreService.searchMembresAvancee(nom, prenom, email, actif, pageable));
    }

    @GetMapping("/actifs")
    @Operation(summary = "Récupérer les membres actifs")
    public ResponseEntity<Page<MembreDTO>> getMembresActifs(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(membreService.getMembresActifs(pageable));
    }

    @GetMapping("/recents")
    @Operation(summary = "Récupérer les membres récents")
    public ResponseEntity<Page<MembreDTO>> getMembresRecents(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(membreService.getMembresRecents(pageable));
    }

    @GetMapping("/avec-penalites")
    @Operation(summary = "Récupérer les membres avec pénalités")
    public ResponseEntity<Page<MembreDTO>> getMembresAvecPenalites(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(membreService.getMembresAvecPenalites(pageable));
    }

    // ==============================
    // ENDPOINTS DE GESTION DES EMPRUNTS
    // ==============================

    @GetMapping("/{id}/emprunts")
    @Operation(summary = "Récupérer l'historique des emprunts d'un membre")
    public ResponseEntity<List<EmpruntDTO>> getHistoriqueEmprunts(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.getHistoriqueEmprunts(id));
    }

    @GetMapping("/{id}/emprunts/en-cours")
    @Operation(summary = "Récupérer les emprunts en cours d'un membre")
    public ResponseEntity<List<EmpruntDTO>> getEmpruntsEnCours(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.getEmpruntsEnCours(id));
    }

    @GetMapping("/{id}/emprunts/en-retard")
    @Operation(summary = "Récupérer les emprunts en retard d'un membre")
    public ResponseEntity<List<EmpruntDTO>> getEmpruntsEnRetard(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.getEmpruntsEnRetard(id));
    }

    // ==============================
    // ENDPOINTS DE GESTION DES RÉSERVATIONS
    // ==============================

    @GetMapping("/{id}/reservations")
    @Operation(summary = "Récupérer les réservations actives d'un membre")
    public ResponseEntity<List<ReservationDTO>> getReservationsActives(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.getReservationsActives(id));
    }

    // ==============================
    // ENDPOINTS DE GESTION DES PÉNALITÉS
    // ==============================

    @GetMapping("/{id}/penalites")
    @Operation(summary = "Calculer le total des pénalités d'un membre")
    public ResponseEntity<Map<String, Object>> getPenalites(@PathVariable Long id) {
        MembreDTO membre = membreService.getMembreById(id);
        Double penalitesRecalculees = membreService.calculerPenalitesTotal(id);

        Map<String, Object> response = new HashMap<>();
        response.put("membreId", id);
        response.put("membreNom", membre.getNomComplet());
        response.put("penalitesActuelles", membre.getPenalitesTotal());
        response.put("penalitesRecalculees", penalitesRecalculees);
        response.put("difference", penalitesRecalculees - membre.getPenalitesTotal());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/penalites/paiement")
    @Operation(summary = "Payer une partie ou la totalité des pénalités")
    public ResponseEntity<Map<String, Object>> payerPenalites(
            @PathVariable Long id,
            @RequestParam Double montant) {

        Double nouveauTotal = membreService.payerPenalites(id, montant);
        MembreDTO membre = membreService.getMembreById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("membreId", id);
        response.put("membreNom", membre.getNomComplet());
        response.put("montantPaye", montant);
        response.put("nouveauTotal", nouveauTotal);
        response.put("message", "Paiement effectué avec succès");

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINTS D'ACTIVATION/DÉSACTIVATION
    // ==============================

    @PatchMapping("/{id}/activer")
    @Operation(summary = "Activer un membre")
    public ResponseEntity<MembreDTO> activerMembre(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.activerMembre(id));
    }

    @PatchMapping("/{id}/desactiver")
    @Operation(summary = "Désactiver un membre")
    public ResponseEntity<MembreDTO> desactiverMembre(@PathVariable Long id) {
        return ResponseEntity.ok(membreService.desactiverMembre(id));
    }

    // ==============================
    // ENDPOINTS DE VÉRIFICATION
    // ==============================

    @GetMapping("/{id}/peut-emprunter")
    @Operation(summary = "Vérifier si un membre peut emprunter")
    public ResponseEntity<Map<String, Object>> checkPeutEmprunter(@PathVariable Long id) {
        boolean peutEmprunter = membreService.checkPeutEmprunter(id);
        MembreDTO membre = membreService.getMembreById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("membreId", id);
        response.put("membreNom", membre.getNomComplet());
        response.put("peutEmprunter", peutEmprunter);
        response.put("empruntsEnCours", membre.getNombreEmpruntsEnCours());
        response.put("limiteEmprunts", 5);
        response.put("membreActif", membre.getActif());

        if (!peutEmprunter) {
            if (!membre.getActif()) {
                response.put("raison", "Le membre est inactif");
            } else if (membre.getNombreEmpruntsEnCours() >= 5) {
                response.put("raison", "Le membre a atteint la limite de 5 emprunts");
            }
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-email")
    @Operation(summary = "Vérifier la disponibilité d'un email")
    public ResponseEntity<Map<String, Boolean>> checkEmailUnique(
            @RequestParam String email,
            @RequestParam(required = false) Long excludeId) {
        boolean isUnique = membreService.checkEmailUnique(email, excludeId);
        return ResponseEntity.ok(Map.of("available", isUnique));
    }

    @GetMapping("/check-numero")
    @Operation(summary = "Vérifier la disponibilité d'un numéro de membre")
    public ResponseEntity<Map<String, Boolean>> checkNumeroUnique(
            @RequestParam String numero,
            @RequestParam(required = false) Long excludeId) {
        boolean isUnique = membreService.checkNumeroUnique(numero, excludeId);
        return ResponseEntity.ok(Map.of("available", isUnique));
    }

    // ==============================
    // ENDPOINTS DE STATISTIQUES
    // ==============================

    @GetMapping("/count")
    @Operation(summary = "Compter le nombre total de membres")
    public ResponseEntity<Map<String, Long>> countTotalMembres() {
        long total = membreService.countTotalMembres();
        long actifs = membreService.countMembresActifs();

        return ResponseEntity.ok(Map.of(
                "total", total,
                "actifs", actifs,
                "inactifs", total - actifs
        ));
    }

    @GetMapping("/stats/nouveaux")
    @Operation(summary = "Compter les nouveaux membres sur une période")
    public ResponseEntity<Map<String, Object>> countNouveauxMembres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        long count = membreService.countNouveauxMembres(debut, fin);

        Map<String, Object> response = new HashMap<>();
        response.put("debut", debut);
        response.put("fin", fin);
        response.put("nombreNouveauxMembres", count);

        return ResponseEntity.ok(response);
    }
}