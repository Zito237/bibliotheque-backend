package com.example.bibliotheque_backend.emprunt;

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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/emprunts")
@RequiredArgsConstructor
@Tag(name = "Emprunts", description = "API de gestion des emprunts")
@CrossOrigin(origins = "http://localhost:3000")
public class EmpruntRestController {

    private final EmpruntService empruntService;

    // ==============================
    // ENDPOINTS CRUD DE BASE
    // ==============================

    @GetMapping
    @Operation(summary = "Récupérer tous les emprunts",
            description = "Retourne une liste paginée de tous les emprunts")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content)
    })
    public ResponseEntity<Page<EmpruntDTO>> getAllEmprunts(
            @PageableDefault(size = 10, sort = "dateEmprunt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getAllEmprunts(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un emprunt par son ID")
    public ResponseEntity<EmpruntDTO> getEmpruntById(@PathVariable Long id) {
        return ResponseEntity.ok(empruntService.getEmpruntById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un emprunt")
    public ResponseEntity<Void> deleteEmprunt(@PathVariable Long id) {
        empruntService.deleteEmprunt(id);
        return ResponseEntity.noContent().build();
    }

    // ==============================
    // ENDPOINTS MÉTIER PRINCIPAUX
    // ==============================

    @PostMapping("/emprunter")
    @Operation(summary = "Emprunter un livre",
            description = "Crée un nouvel emprunt après vérification de la disponibilité")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Emprunt créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content),
            @ApiResponse(responseCode = "409", description = "Livre non disponible ou membre ne peut pas emprunter", content = @Content)
    })
    public ResponseEntity<EmpruntDTO> emprunterLivre(
            @RequestParam Long livreId,
            @RequestParam Long membreId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(empruntService.emprunterLivre(livreId, membreId));
    }

    @PostMapping("/{id}/retourner")
    @Operation(summary = "Retourner un livre",
            description = "Marque un emprunt comme retourné et calcule les pénalités si nécessaire")
    public ResponseEntity<EmpruntDTO> retournerLivre(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal penalitePayee) {

        if (penalitePayee != null && penalitePayee.compareTo(BigDecimal.ZERO) > 0) {
            return ResponseEntity.ok(empruntService.retournerLivreAvecPenalite(id, penalitePayee));
        }
        return ResponseEntity.ok(empruntService.retournerLivre(id));
    }

    @PostMapping("/{id}/prolonger")
    @Operation(summary = "Prolonger un emprunt",
            description = "Prolonge la durée d'un emprunt de 14 jours (une seule fois maximum)")
    public ResponseEntity<EmpruntDTO> prolongerEmprunt(@PathVariable Long id) {
        return ResponseEntity.ok(empruntService.prolongerEmprunt(id));
    }

    // ==============================
    // ENDPOINTS DE RECHERCHE PAR FILTRES
    // ==============================

    @GetMapping("/livre/{livreId}")
    @Operation(summary = "Récupérer les emprunts d'un livre")
    public ResponseEntity<Page<EmpruntDTO>> getEmpruntsByLivre(
            @PathVariable Long livreId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getEmpruntsByLivre(livreId, pageable));
    }

    @GetMapping("/membre/{membreId}")
    @Operation(summary = "Récupérer les emprunts d'un membre")
    public ResponseEntity<Page<EmpruntDTO>> getEmpruntsByMembre(
            @PathVariable Long membreId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getEmpruntsByMembre(membreId, pageable));
    }

    @GetMapping("/en-cours")
    @Operation(summary = "Récupérer tous les emprunts en cours")
    public ResponseEntity<Page<EmpruntDTO>> getEmpruntsEnCours(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getEmpruntsEnCours(pageable));
    }

    @GetMapping("/en-retard")
    @Operation(summary = "Récupérer tous les emprunts en retard")
    public ResponseEntity<Page<EmpruntDTO>> getEmpruntsEnRetard(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getEmpruntsEnRetard(pageable));
    }

    @GetMapping("/retournes")
    @Operation(summary = "Récupérer tous les emprunts retournés")
    public ResponseEntity<Page<EmpruntDTO>> getEmpruntsRetournes(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(empruntService.getEmpruntsRetournes(pageable));
    }

    @GetMapping("/a-retourner-aujourdhui")
    @Operation(summary = "Récupérer les emprunts à retourner aujourd'hui")
    public ResponseEntity<List<EmpruntDTO>> getEmpruntsARetournerAujourdhui() {
        return ResponseEntity.ok(empruntService.getEmpruntsARetournerAujourdhui());
    }

    // ==============================
    // ENDPOINTS DE VÉRIFICATION
    // ==============================

    @GetMapping("/verifier-disponibilite")
    @Operation(summary = "Vérifier si un livre est disponible pour l'emprunt")
    public ResponseEntity<Map<String, Object>> checkDisponibiliteLivre(@RequestParam Long livreId) {
        boolean disponible = empruntService.isLivreDisponiblePourEmprunt(livreId);

        Map<String, Object> response = new HashMap<>();
        response.put("livreId", livreId);
        response.put("disponible", disponible);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/verifier-membre/{membreId}")
    @Operation(summary = "Vérifier si un membre peut emprunter")
    public ResponseEntity<Map<String, Object>> checkMembrePeutEmprunter(@PathVariable Long membreId) {
        boolean peutEmprunter = empruntService.isMembrePeutEmprunter(membreId);

        Map<String, Object> response = new HashMap<>();
        response.put("membreId", membreId);
        response.put("peutEmprunter", peutEmprunter);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/verifier-prolongation")
    @Operation(summary = "Vérifier si un emprunt peut être prolongé")
    public ResponseEntity<Map<String, Object>> checkEmpruntProlongeable(@PathVariable Long id) {
        boolean prolongeable = empruntService.isEmpruntProlongeable(id);
        EmpruntDTO emprunt = empruntService.getEmpruntById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("empruntId", id);
        response.put("prolongeable", prolongeable);
        response.put("dejaProlonge", emprunt.getProlonge());
        response.put("dateRetourPrevue", emprunt.getDateRetourPrevue());

        if (!prolongeable) {
            if (emprunt.getProlonge()) {
                response.put("raison", "Cet emprunt a déjà été prolongé une fois");
            } else if (emprunt.getStatut() != Emprunt.StatutEmprunt.EN_COURS) {
                response.put("raison", "Seuls les emprunts en cours peuvent être prolongés");
            } else if (emprunt.getDateRetourPrevue().isBefore(LocalDate.now())) {
                response.put("raison", "Impossible de prolonger un emprunt déjà en retard");
            }
        }

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINTS DE CALCUL DES PÉNALITÉS
    // ==============================

    @GetMapping("/{id}/penalite")
    @Operation(summary = "Calculer la pénalité pour un emprunt")
    public ResponseEntity<Map<String, Object>> calculerPenalite(@PathVariable Long id) {
        EmpruntDTO emprunt = empruntService.getEmpruntById(id);
        BigDecimal penalite = empruntService.calculerPenalite(id);

        Map<String, Object> response = new HashMap<>();
        response.put("empruntId", id);
        response.put("livreTitre", emprunt.getLivreTitre());
        response.put("dateRetourPrevue", emprunt.getDateRetourPrevue());
        response.put("dateRetourEffective", emprunt.getDateRetourEffective());
        response.put("joursDeRetard", emprunt.getJoursDeRetard());
        response.put("penalite", penalite);
        response.put("tauxJournalier", BigDecimal.valueOf(0.50));

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINTS DE STATISTIQUES
    // ==============================

    @GetMapping("/stats")
    @Operation(summary = "Obtenir les statistiques des emprunts")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        return ResponseEntity.ok(empruntService.getStatistiquesEmprunts());
    }

    @GetMapping("/stats/top-livres")
    @Operation(summary = "Obtenir les livres les plus empruntés")
    public ResponseEntity<List<Object[]>> getTopLivresEmpruntes(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(empruntService.getTopLivresEmpruntes(limit));
    }

    @GetMapping("/stats/top-membres")
    @Operation(summary = "Obtenir les membres les plus emprunteurs")
    public ResponseEntity<List<Object[]>> getTopMembresEmprunteurs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(empruntService.getTopMembresEmprunteurs(limit));
    }

    @GetMapping("/stats/periode")
    @Operation(summary = "Compter les emprunts sur une période")
    public ResponseEntity<Map<String, Object>> countEmpruntsByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        long count = empruntService.countEmpruntsByPeriode(debut, fin);

        Map<String, Object> response = new HashMap<>();
        response.put("debut", debut);
        response.put("fin", fin);
        response.put("nombreEmprunts", count);

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINT POUR ADMIN - MISE À JOUR MANUELLE
    // ==============================

    @PostMapping("/admin/update-statuts")
    @Operation(summary = "Mettre à jour manuellement les statuts des emprunts en retard")
    public ResponseEntity<Map<String, Integer>> updateStatutsEnRetard() {
        int updatedCount = empruntService.updateStatutsEnRetard();

        Map<String, Integer> response = new HashMap<>();
        response.put("empruntsMisAJour", updatedCount);

        return ResponseEntity.ok(response);
    }
}