package com.example.bibliotheque_backend.statistique;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stats")
@RequiredArgsConstructor
@Tag(name = "Statistiques", description = "API de gestion des statistiques et rapports")
@CrossOrigin(origins = "http://localhost:3000")
public class StatsController {

    private final StatsService statsService;

    // ==============================
    // DASHBOARD
    // ==============================

    @GetMapping("/dashboard")
    @Operation(summary = "Récupérer toutes les statistiques pour le tableau de bord")
    public ResponseEntity<StatsDTO> getDashboardStats() {
        return ResponseEntity.ok(statsService.getDashboardStats());
    }

    @GetMapping("/periode")
    @Operation(summary = "Récupérer les statistiques pour une période spécifique")
    public ResponseEntity<StatsDTO> getStatsByPeriode(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getStatsByPeriode(debut, fin));
    }

    @GetMapping("/comparatives")
    @Operation(summary = "Comparer deux périodes")
    public ResponseEntity<Map<String, Object>> getStatsComparatives(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periode1Debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periode1Fin,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periode2Debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periode2Fin) {
        return ResponseEntity.ok(statsService.getStatsComparatives(
                periode1Debut, periode1Fin, periode2Debut, periode2Fin));
    }

    // ==============================
    // ALIAS ENDPOINTS (pour compatibilité avec le frontend)
    // ==============================

    @GetMapping("/livres-populaires")
    @Operation(summary = "Livres les plus empruntés (alias)")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresPopulaires(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresLesPlusEmpruntes(limit));
    }

    @GetMapping("/taux-occupation")
    @Operation(summary = "Taux d'occupation (alias)")
    public ResponseEntity<Double> getTauxOccupationSimple(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return ResponseEntity.ok(statsService.getTauxOccupation(date));
    }

    @GetMapping("/membres-actifs")
    @Operation(summary = "Membres les plus actifs (alias)")
    public ResponseEntity<List<StatsDTO.MembreStatsDTO>> getMembresActifs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getMembresLesPlusActifs(limit));
    }

    // ==============================
    // STATISTIQUES LIVRES
    // ==============================

    @GetMapping("/livres/populaires")
    @Operation(summary = "Livres les plus empruntés")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresLesPlusEmpruntes(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresLesPlusEmpruntes(limit));
    }

    @GetMapping("/livres/reserves")
    @Operation(summary = "Livres les plus réservés")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresLesPlusReserves(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresLesPlusReserves(limit));
    }

    @GetMapping("/livres/retards")
    @Operation(summary = "Livres avec le plus de retards")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresAvecPlusRetard(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresAvecPlusRetard(limit));
    }

    @GetMapping("/livres/jamais-empruntes")
    @Operation(summary = "Livres jamais empruntés")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresJamaisEmpruntes() {
        return ResponseEntity.ok(statsService.getLivresJamaisEmpruntes());
    }

    @GetMapping("/livres/categories")
    @Operation(summary = "Statistiques par catégorie")
    public ResponseEntity<List<StatsDTO.CategorieStatsDTO>> getStatsParCategorie() {
        return ResponseEntity.ok(statsService.getStatsParCategorie());
    }

    @GetMapping("/livres/repartition-categories")
    @Operation(summary = "Répartition des livres par catégorie")
    public ResponseEntity<Map<String, Long>> getRepartitionLivresParCategorie() {
        return ResponseEntity.ok(statsService.getRepartitionLivresParCategorie());
    }

    @GetMapping("/livres/taux-disponibilite")
    @Operation(summary = "Taux de disponibilité moyen")
    public ResponseEntity<Double> getTauxDisponibiliteMoyen() {
        return ResponseEntity.ok(statsService.getTauxDisponibiliteMoyen());
    }

    // ==============================
    // STATISTIQUES MEMBRES
    // ==============================

    @GetMapping("/membres/actifs")
    @Operation(summary = "Membres les plus actifs")
    public ResponseEntity<List<StatsDTO.MembreStatsDTO>> getMembresLesPlusActifs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getMembresLesPlusActifs(limit));
    }

    @GetMapping("/membres/retards")
    @Operation(summary = "Membres avec le plus de retards")
    public ResponseEntity<List<StatsDTO.MembreStatsDTO>> getMembresAvecPlusRetards(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getMembresAvecPlusRetards(limit));
    }

    @GetMapping("/membres/penalites")
    @Operation(summary = "Membres avec le plus de pénalités")
    public ResponseEntity<List<StatsDTO.MembreStatsDTO>> getMembresAvecPlusPenalites(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getMembresAvecPlusPenalites(limit));
    }

    @GetMapping("/membres/repartition-villes")
    @Operation(summary = "Répartition des membres par ville")
    public ResponseEntity<Map<String, Long>> getRepartitionMembresParVille() {
        return ResponseEntity.ok(statsService.getRepartitionMembresParVille());
    }

    @GetMapping("/membres/evolution-inscriptions")
    @Operation(summary = "Évolution des inscriptions")
    public ResponseEntity<List<StatsDTO.MoisStatsDTO>> getEvolutionInscriptions(
            @RequestParam(defaultValue = "12") int mois) {
        return ResponseEntity.ok(statsService.getEvolutionInscriptions(mois));
    }

    // ==============================
    // STATISTIQUES EMPRUNTS
    // ==============================

    @GetMapping("/emprunts/par-jour")
    @Operation(summary = "Emprunts par jour")
    public ResponseEntity<List<StatsDTO.EmpruntStatsDTO>> getEmpruntsParJour(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getEmpruntsParJour(debut, fin));
    }

    @GetMapping("/emprunts/par-mois")
    @Operation(summary = "Emprunts par mois")
    public ResponseEntity<List<StatsDTO.MoisStatsDTO>> getEmpruntsParMois(
            @RequestParam(defaultValue = "#{T(java.time.LocalDate).now().getYear()}") int annee) {
        return ResponseEntity.ok(statsService.getEmpruntsParMois(annee));
    }

    @GetMapping("/emprunts/taux-retour")
    @Operation(summary = "Taux de retour à temps")
    public ResponseEntity<Double> getTauxRetourATemps(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getTauxRetourATemps(debut, fin));
    }

    @GetMapping("/emprunts/duree-moyenne")
    @Operation(summary = "Durée moyenne d'emprunt")
    public ResponseEntity<Double> getDureeMoyenneEmprunt() {
        return ResponseEntity.ok(statsService.getDureeMoyenneEmprunt());
    }

    @GetMapping("/emprunts/penalites")
    @Operation(summary = "Statistiques des pénalités")
    public ResponseEntity<Map<String, Object>> getStatsPenalites() {
        return ResponseEntity.ok(statsService.getStatsPenalites());
    }

    // ==============================
    // STATISTIQUES RÉSERVATIONS
    // ==============================

    @GetMapping("/reservations/par-jour")
    @Operation(summary = "Réservations par jour")
    public ResponseEntity<List<StatsDTO.ReservationStatsDTO>> getReservationsParJour(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getReservationsParJour(debut, fin));
    }

    @GetMapping("/reservations/taux-conversion")
    @Operation(summary = "Taux de conversion des réservations")
    public ResponseEntity<Double> getTauxConversionReservations(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getTauxConversionReservations(debut, fin));
    }

    @GetMapping("/reservations/duree-conversion")
    @Operation(summary = "Durée moyenne avant conversion")
    public ResponseEntity<Double> getDureeMoyenneAvantConversion() {
        return ResponseEntity.ok(statsService.getDureeMoyenneAvantConversion());
    }

    @GetMapping("/reservations/non-converties")
    @Operation(summary = "Livres réservés mais jamais empruntés")
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresReservesNonEmpruntes(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresReservesNonEmpruntes(limit));
    }

    // ==============================
    // STATISTIQUES DE PERFORMANCE
    // ==============================

    @GetMapping("/performance/taux-occupation")
    @Operation(summary = "Taux d'occupation")
    public ResponseEntity<Double> getTauxOccupation(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        if (date == null) {
            date = LocalDate.now();
        }
        return ResponseEntity.ok(statsService.getTauxOccupation(date));
    }

    @GetMapping("/performance/taux-occupation/jour")
    @Operation(summary = "Taux d'occupation par jour")
    public ResponseEntity<List<Map<String, Object>>> getTauxOccupationParJour(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getTauxOccupationParJour(debut, fin));
    }

    @GetMapping("/performance/taux-rotation")
    @Operation(summary = "Taux de rotation des livres")
    public ResponseEntity<Double> getTauxRotationLivres(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {
        return ResponseEntity.ok(statsService.getTauxRotationLivres(debut, fin));
    }

    @GetMapping("/performance/heures-pointe")
    @Operation(summary = "Heures de pointe")
    public ResponseEntity<Map<Integer, Long>> getHeuresDePointe() {
        return ResponseEntity.ok(statsService.getHeuresDePointe());
    }

    // ==============================
    // PRÉVISIONS ET TENDANCES
    // ==============================

    @GetMapping("/previsions/emprunts")
    @Operation(summary = "Prévisions d'emprunts")
    public ResponseEntity<Map<LocalDate, Long>> getPrevisionsEmprunts(
            @RequestParam(defaultValue = "7") int jours) {
        return ResponseEntity.ok(statsService.getPrevisionsEmprunts(jours));
    }

    @GetMapping("/tendances")
    @Operation(summary = "Analyse des tendances")
    public ResponseEntity<Map<String, Object>> getTendances() {
        return ResponseEntity.ok(statsService.getTendances());
    }

    // ==============================
    // EXPORTS
    // ==============================

    @GetMapping("/export/csv")
    @Operation(summary = "Exporter les statistiques au format CSV")
    public ResponseEntity<String> exportCSV(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        String csv = statsService.genererRapportCSV(debut, fin);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=statistiques_" + debut + "_" + fin + ".csv")
                .contentType(MediaType.TEXT_PLAIN)
                .body(csv);
    }

    @GetMapping("/export/pdf")
    @Operation(summary = "Exporter les statistiques au format PDF")
    public ResponseEntity<byte[]> exportPDF(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        byte[] pdf = statsService.genererRapportPDF(debut, fin);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=statistiques_" + debut + "_" + fin + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/export/excel")
    @Operation(summary = "Exporter les statistiques au format Excel")
    public ResponseEntity<byte[]> exportExcel(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin) {

        byte[] excel = statsService.genererRapportExcel(debut, fin);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=statistiques_" + debut + "_" + fin + ".xlsx")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(excel);
    }
}