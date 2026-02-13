
package com.example.bibliotheque_backend.reservation;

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
import com.example.bibliotheque_backend.reservation.ReservationService;
import com.example.bibliotheque_backend.reservation.ReservationDTO;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations", description = "API de gestion des réservations")
@CrossOrigin(origins = "http://localhost:3000")
public class ReservationRestController {

    private final ReservationService reservationService;

    // ==============================
    // ENDPOINTS CRUD DE BASE
    // ==============================

    @GetMapping
    @Operation(summary = "Récupérer toutes les réservations",
            description = "Retourne une liste paginée de toutes les réservations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content)
    })
    public ResponseEntity<Page<ReservationDTO>> getAllReservations(
            @PageableDefault(size = 10, sort = "dateReservation", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(reservationService.getAllReservations(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer une réservation par son ID")
    public ResponseEntity<ReservationDTO> getReservationById(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationById(id));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer une réservation")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservationService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }

    // ==============================
    // ENDPOINTS MÉTIER PRINCIPAUX
    // ==============================

    @PostMapping
    @Operation(summary = "Créer une nouvelle réservation",
            description = "Crée une réservation pour un livre non disponible")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Réservation créée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content),
            @ApiResponse(responseCode = "409", description = "Livre disponible ou réservation déjà existante", content = @Content)
    })
    public ResponseEntity<ReservationDTO> createReservation(@Valid @RequestBody ReservationDTO reservationDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.createReservation(reservationDTO));
    }

    @PostMapping("/reserver")
    @Operation(summary = "Réserver un livre",
            description = "Méthode simplifiée pour réserver un livre avec livreId et membreId")
    public ResponseEntity<ReservationDTO> reserverLivre(
            @RequestParam Long livreId,
            @RequestParam Long membreId) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reservationService.reserverLivre(livreId, membreId));
    }

    @PostMapping("/{id}/annuler")
    @Operation(summary = "Annuler une réservation")
    public ResponseEntity<ReservationDTO> annulerReservation(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.annulerReservation(id));
    }

    @PostMapping("/{id}/notifier")
    @Operation(summary = "Notifier la disponibilité d'un livre",
            description = "Marque une réservation comme notifiée lorsque le livre devient disponible")
    public ResponseEntity<ReservationDTO> notifierDisponibilite(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.notifierDisponibilite(id));
    }

    @PostMapping("/{id}/convertir")
    @Operation(summary = "Convertir une réservation en emprunt",
            description = "Transforme une réservation active en emprunt")
    public ResponseEntity<ReservationDTO> convertirEnEmprunt(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.convertirEnEmprunt(id));
    }

    // ==============================
    // ENDPOINTS DE RECHERCHE PAR FILTRES
    // ==============================

    @GetMapping("/livre/{livreId}")
    @Operation(summary = "Récupérer les réservations d'un livre")
    public ResponseEntity<Page<ReservationDTO>> getReservationsByLivre(
            @PathVariable Long livreId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reservationService.getReservationsByLivre(livreId, pageable));
    }

    @GetMapping("/livre/{livreId}/actives")
    @Operation(summary = "Récupérer les réservations actives d'un livre")
    public ResponseEntity<List<ReservationDTO>> getReservationsActivesByLivre(@PathVariable Long livreId) {
        return ResponseEntity.ok(reservationService.getReservationsActivesByLivre(livreId));
    }

    @GetMapping("/livre/{livreId}/file-attente")
    @Operation(summary = "Récupérer la file d'attente pour un livre")
    public ResponseEntity<List<ReservationDTO>> getFileAttenteByLivre(@PathVariable Long livreId) {
        return ResponseEntity.ok(reservationService.getFileAttenteByLivre(livreId));
    }

    @GetMapping("/livre/{livreId}/position")
    @Operation(summary = "Obtenir la position d'un membre dans la file d'attente")
    public ResponseEntity<Map<String, Object>> getPositionDansFileAttente(
            @PathVariable Long livreId,
            @RequestParam Long membreId) {

        Integer position = reservationService.getPositionDansFileAttente(livreId, membreId);

        Map<String, Object> response = new HashMap<>();
        response.put("livreId", livreId);
        response.put("membreId", membreId);
        response.put("position", position);
        response.put("dansFileAttente", position != null);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/membre/{membreId}")
    @Operation(summary = "Récupérer les réservations d'un membre")
    public ResponseEntity<Page<ReservationDTO>> getReservationsByMembre(
            @PathVariable Long membreId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reservationService.getReservationsByMembre(membreId, pageable));
    }

    @GetMapping("/membre/{membreId}/actives")
    @Operation(summary = "Récupérer les réservations actives d'un membre")
    public ResponseEntity<List<ReservationDTO>> getReservationsActivesByMembre(@PathVariable Long membreId) {
        return ResponseEntity.ok(reservationService.getReservationsActivesByMembre(membreId));
    }

    @GetMapping("/statut/{statut}")
    @Operation(summary = "Récupérer les réservations par statut")
    public ResponseEntity<Page<ReservationDTO>> getReservationsByStatut(
            @PathVariable Reservation.StatutReservation statut,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reservationService.getReservationsByStatut(statut, pageable));
    }

    @GetMapping("/actives")
    @Operation(summary = "Récupérer toutes les réservations actives")
    public ResponseEntity<Page<ReservationDTO>> getReservationsActives(
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(reservationService.getReservationsActives(pageable));
    }

    @GetMapping("/a-notifier")
    @Operation(summary = "Récupérer les réservations à notifier")
    public ResponseEntity<List<ReservationDTO>> getReservationsANotifier() {
        return ResponseEntity.ok(reservationService.getReservationsANotifier());
    }

    @GetMapping("/expirees")
    @Operation(summary = "Récupérer les réservations expirées")
    public ResponseEntity<List<ReservationDTO>> getReservationsExpirees() {
        return ResponseEntity.ok(reservationService.getReservationsExpirees());
    }

    // ==============================
    // ENDPOINTS DE VÉRIFICATION
    // ==============================

    @GetMapping("/verifier-reservable")
    @Operation(summary = "Vérifier si un livre peut être réservé")
    public ResponseEntity<Map<String, Object>> checkLivreReservable(@RequestParam Long livreId) {
        boolean reservable = reservationService.isLivreReservable(livreId);

        Map<String, Object> response = new HashMap<>();
        response.put("livreId", livreId);
        response.put("reservable", reservable);
        response.put("message", reservable ?
                "Ce livre peut être réservé" :
                "Ce livre est disponible, vous pouvez l'emprunter directement");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/verifier-membre/{membreId}")
    @Operation(summary = "Vérifier si un membre peut réserver")
    public ResponseEntity<Map<String, Object>> checkMembrePeutReserver(@PathVariable Long membreId) {
        boolean peutReserver = reservationService.isMembrePeutReserver(membreId);

        Map<String, Object> response = new HashMap<>();
        response.put("membreId", membreId);
        response.put("peutReserver", peutReserver);

        if (!peutReserver) {
            long reservationsActives = reservationService.getReservationsActivesByMembre(membreId).size();
            response.put("reservationsActives", reservationsActives);
            response.put("limiteReservations", 3);
            response.put("raison", "Limite de réservations atteinte ou membre inactif");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/active")
    @Operation(summary = "Vérifier si une réservation est active")
    public ResponseEntity<Map<String, Object>> checkReservationActive(@PathVariable Long id) {
        boolean active = reservationService.isReservationActive(id);
        ReservationDTO reservation = reservationService.getReservationById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("reservationId", id);
        response.put("active", active);
        response.put("statut", reservation.getStatut());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}/expiree")
    @Operation(summary = "Vérifier si une réservation est expirée")
    public ResponseEntity<Map<String, Object>> checkReservationExpiree(@PathVariable Long id) {
        boolean expiree = reservationService.isReservationExpiree(id);
        ReservationDTO reservation = reservationService.getReservationById(id);

        Map<String, Object> response = new HashMap<>();
        response.put("reservationId", id);
        response.put("expiree", expiree);
        response.put("dateExpiration", reservation.getDateExpiration());

        if (expiree) {
            response.put("message", "Cette réservation a expiré");
        }

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINTS DE STATISTIQUES
    // ==============================

    @GetMapping("/stats")
    @Operation(summary = "Obtenir les statistiques des réservations")
    public ResponseEntity<Map<String, Object>> getStatistiques() {
        return ResponseEntity.ok(reservationService.getStatistiquesReservations());
    }

    @GetMapping("/stats/top-livres")
    @Operation(summary = "Obtenir les livres les plus réservés")
    public ResponseEntity<List<Object[]>> getTopLivresReserves(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reservationService.getTopLivresReserves(limit));
    }

    @GetMapping("/stats/top-membres")
    @Operation(summary = "Obtenir les membres qui réservent le plus")
    public ResponseEntity<List<Object[]>> getTopMembresReserveurs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(reservationService.getTopMembresReserveurs(limit));
    }

    @GetMapping("/stats/periode")
    @Operation(summary = "Compter les réservations sur une période")
    public ResponseEntity<Map<String, Object>> countReservationsByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        long count = reservationService.countReservationsByPeriode(debut, fin);

        Map<String, Object> response = new HashMap<>();
        response.put("debut", debut);
        response.put("fin", fin);
        response.put("nombreReservations", count);

        return ResponseEntity.ok(response);
    }

    // ==============================
    // ENDPOINTS POUR ADMIN
    // ==============================

    @PostMapping("/admin/recalculer-positions")
    @Operation(summary = "Recalculer les positions dans la file d'attente")
    public ResponseEntity<Map<String, Object>> recalculerPositions(@RequestParam Long livreId) {
        reservationService.recalculerPositions(livreId);

        Map<String, Object> response = new HashMap<>();
        response.put("livreId", livreId);
        response.put("message", "Positions recalculées avec succès");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/update-expirees")
    @Operation(summary = "Mettre à jour manuellement les réservations expirées")
    public ResponseEntity<Map<String, Integer>> updateReservationsExpirees() {
        int updatedCount = reservationService.updateReservationsExpirees();

        Map<String, Integer> response = new HashMap<>();
        response.put("reservationsExpirees", updatedCount);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/admin/process-notifications")
    @Operation(summary = "Traiter manuellement les notifications")
    public ResponseEntity<Map<String, Integer>> processNotifications() {
        int processedCount = reservationService.processNotificationsAutomatiques();

        Map<String, Integer> response = new HashMap<>();
        response.put("notificationsEnvoyees", processedCount);

        return ResponseEntity.ok(response);
    }
}