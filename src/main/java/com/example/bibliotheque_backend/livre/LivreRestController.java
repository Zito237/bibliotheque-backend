package com.example.bibliotheque_backend.livre;

import com.example.bibliotheque_backend.statistique.StatsDTO;
import com.example.bibliotheque_backend.statistique.StatsService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/livres")
@RequiredArgsConstructor
@Tag(name = "Livres", description = "API de gestion des livres")
@CrossOrigin(origins = "http://localhost:3000")
public class LivreRestController {

    private final LivreService livreService;
    private final StatsService statsService;

    @GetMapping
    @Operation(summary = "Récupérer tous les livres", description = "Retourne une liste paginée de tous les livres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content)
    })
    public ResponseEntity<Page<LivreDTO>> getAllLivres(
            @PageableDefault(size = 10, sort = "titre", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(livreService.getAllLivres(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un livre par son ID")
    public ResponseEntity<LivreDTO> getLivreById(@PathVariable Long id) {
        return ResponseEntity.ok(livreService.getLivreById(id));
    }

    @GetMapping("/isbn/{isbn}")
    @Operation(summary = "Récupérer un livre par son ISBN")
    public ResponseEntity<LivreDTO> getLivreByIsbn(@PathVariable String isbn) {
        return ResponseEntity.ok(livreService.getLivreByIsbn(isbn));
    }

    @GetMapping("/search")
    @Operation(summary = "Rechercher des livres")
    public ResponseEntity<Page<LivreDTO>> searchLivres(
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String auteur,
            @RequestParam(required = false) String categorie,
            @RequestParam(required = false) Boolean disponible,
            @RequestParam(required = false) String q,
            @PageableDefault(size = 10) Pageable pageable) {

        if (q != null && !q.isEmpty()) {
            return ResponseEntity.ok(livreService.searchLivres(q, pageable));
        }

        return ResponseEntity.ok(livreService.searchLivresAvancee(titre, auteur, categorie, disponible, pageable));
    }

    @GetMapping("/categorie/{categorie}")
    @Operation(summary = "Récupérer les livres par catégorie")
    public ResponseEntity<Page<LivreDTO>> getLivresByCategorie(
            @PathVariable String categorie,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(livreService.getLivresByCategorie(categorie, pageable));
    }

    @GetMapping("/disponible")
    @Operation(summary = "Récupérer les livres par disponibilité")
    public ResponseEntity<Page<LivreDTO>> getLivresByDisponible(
            @RequestParam Boolean disponible,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(livreService.getLivresByDisponible(disponible, pageable));
    }

    @GetMapping("/categories")
    @Operation(summary = "Récupérer toutes les catégories")
    public ResponseEntity<List<String>> getAllCategories() {
        return ResponseEntity.ok(livreService.getAllCategories());
    }

    @GetMapping("/{id}/disponible")
    @Operation(summary = "Vérifier la disponibilité d'un livre")
    public ResponseEntity<Boolean> checkDisponibilite(@PathVariable Long id) {
        return ResponseEntity.ok(livreService.isLivreDisponible(id));
    }

    @PostMapping
    @Operation(summary = "Créer un nouveau livre")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Livre créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides", content = @Content),
            @ApiResponse(responseCode = "409", description = "ISBN déjà existant", content = @Content)
    })
    public ResponseEntity<LivreDTO> createLivre(@Valid @RequestBody LivreDTO livreDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(livreService.createLivre(livreDTO));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Mettre à jour un livre")
    public ResponseEntity<LivreDTO> updateLivre(@PathVariable Long id, @Valid @RequestBody LivreDTO livreDTO) {
        return ResponseEntity.ok(livreService.updateLivre(id, livreDTO));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un livre")
    public ResponseEntity<Void> deleteLivre(@PathVariable Long id) {
        livreService.deleteLivre(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/{id}/cover", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Uploader la couverture d'un livre")
    public ResponseEntity<String> uploadCover(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        String fileName = livreService.uploadCover(id, file);
        return ResponseEntity.ok(fileName);
    }

    @GetMapping("/count")
    @Operation(summary = "Compter le nombre total de livres")
    public ResponseEntity<Long> countTotalLivres() {
        return ResponseEntity.ok(livreService.countTotalLivres());
    }

@GetMapping("/count/disponibles")
    @Operation(summary = "Compter le nombre de livres disponibles")
    public ResponseEntity<Long> countLivresDisponibles() {
        return ResponseEntity.ok(livreService.countLivresDisponibles());
    }

    @GetMapping("/populaires")
    @Operation(summary = "Livres les plus populaires (les plus empruntés)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Liste des livres populaires récupérée avec succès"),
            @ApiResponse(responseCode = "500", description = "Erreur interne du serveur", content = @Content)
    })
    public ResponseEntity<List<StatsDTO.LivreStatsDTO>> getLivresPopulaires(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(statsService.getLivresLesPlusEmpruntes(limit));
    }
}
