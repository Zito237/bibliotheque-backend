package com.example.bibliotheque_backend.livre;

import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.common.exception.NotFoundException;
import com.example.bibliotheque_backend.common.exception.ValidationException;
import com.example.bibliotheque_backend.emprunt.EmpruntRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FilenameUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
@Slf4j
public class LivreServiceImpl implements LivreService {

    private final LivreRepository livreRepository;
    private final LivreMapper livreMapper;

    @Value("${file.upload-dir:./uploads/}")
    private String uploadDir;

    @Override
    public LivreDTO createLivre(LivreDTO livreDTO) {
        log.info("Création d'un nouveau livre: {}", livreDTO.getTitre());

        // Validation de l'ISBN unique
        if (livreRepository.existsByIsbn(livreDTO.getIsbn())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("isbn", "Un livre avec cet ISBN existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        Livre livre = livreMapper.toEntity(livreDTO);

        // S'assurer que le nombre d'exemplaires est défini
        if (livre.getNombreExemplaires() == null) {
            livre.setNombreExemplaires(1);
        }

        // Définir la disponibilité en fonction du nombre d'exemplaires
        livre.setDisponible(livre.getNombreExemplaires() > 0);

        Livre savedLivre = livreRepository.save(livre);
        log.info("Livre créé avec succès, ID: {}", savedLivre.getId());

        return livreMapper.toDto(savedLivre);
    }

    @Override
    public LivreDTO updateLivre(Long id, LivreDTO livreDTO) {
        log.info("Mise à jour du livre ID: {}", id);

        Livre existingLivre = livreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Livre", id));

        // Vérifier si l'ISBN est modifié et déjà utilisé
        if (!existingLivre.getIsbn().equals(livreDTO.getIsbn()) &&
                livreRepository.existsByIsbn(livreDTO.getIsbn())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("isbn", "Un livre avec cet ISBN existe déjà");
            throw new ValidationException("Erreur de validation", errors);
        }

        livreMapper.updateEntity(existingLivre, livreDTO);

        // Mettre à jour la disponibilité
        existingLivre.setDisponible(existingLivre.getNombreExemplaires() > 0);

        Livre updatedLivre = livreRepository.save(existingLivre);
        log.info("Livre mis à jour avec succès, ID: {}", updatedLivre.getId());

        return livreMapper.toDto(updatedLivre);
    }

    @Override
    @Transactional(readOnly = true)
    public LivreDTO getLivreById(Long id) {
        log.debug("Recherche du livre ID: {}", id);
        Livre livre = livreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Livre", id));
        return livreMapper.toDto(livre);
    }

    @Override
    @Transactional(readOnly = true)
    public LivreDTO getLivreByIsbn(String isbn) {
        log.debug("Recherche du livre ISBN: {}", isbn);
        Livre livre = livreRepository.findByIsbn(isbn)
                .orElseThrow(() -> new NotFoundException("Livre", "ISBN", isbn));
        return livreMapper.toDto(livre);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> getAllLivres(Pageable pageable) {
        log.debug("Récupération de tous les livres, page: {}, taille: {}",
                pageable.getPageNumber(), pageable.getPageSize());
        return livreRepository.findAllOrderedByTitre(pageable)
                .map(livreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> searchLivres(String searchTerm, Pageable pageable) {
        log.debug("Recherche de livres avec le terme: {}", searchTerm);
        return livreRepository.searchLivres(searchTerm, pageable)
                .map(livreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> searchLivresAvancee(String titre, String auteur, String categorie,
                                              Boolean disponible, Pageable pageable) {
        log.debug("Recherche avancée de livres");
        return livreRepository.searchLivresAvancee(titre, auteur, categorie, disponible, pageable)
                .map(livreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> getLivresByCategorie(String categorie, Pageable pageable) {
        log.debug("Récupération des livres de la catégorie: {}", categorie);
        return livreRepository.findByCategorieIgnoreCase(categorie, pageable)
                .map(livreMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> getLivresByDisponible(Boolean disponible, Pageable pageable) {
        log.debug("Récupération des livres disponibles: {}", disponible);
        return livreRepository.findByDisponible(disponible, pageable)
                .map(livreMapper::toDto);
    }

    @Override
    public void deleteLivre(Long id) {
        log.info("Suppression du livre ID: {}", id);

        if (!livreRepository.existsById(id)) {
            throw new NotFoundException("Livre", id);
        }

        livreRepository.deleteById(id);
        log.info("Livre supprimé avec succès, ID: {}", id);
    }

    @Override
    public String uploadCover(Long id, MultipartFile file) {
        log.info("Upload de la couverture pour le livre ID: {}", id);

        Livre livre = livreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Livre", id));

        try {
            // Créer le répertoire d'upload s'il n'existe pas
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // Générer un nom de fichier unique
            String extension = FilenameUtils.getExtension(file.getOriginalFilename());
            String fileName = UUID.randomUUID().toString() + "." + extension;
            Path filePath = uploadPath.resolve(fileName);

            // Sauvegarder le fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            // Supprimer l'ancienne couverture si elle existe
            if (livre.getImageCouverture() != null) {
                Path oldFilePath = uploadPath.resolve(livre.getImageCouverture());
                Files.deleteIfExists(oldFilePath);
            }

            // Mettre à jour le livre
            livre.setImageCouverture(fileName);
            livreRepository.save(livre);

            log.info("Couverture uploadée avec succès pour le livre ID: {}", id);
            return fileName;

        } catch (IOException e) {
            log.error("Erreur lors de l'upload du fichier", e);
            throw new BusinessException("Erreur lors de l'upload du fichier: " + e.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isLivreDisponible(Long id) {
        Livre livre = livreRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Livre", id));
        return livre.getDisponible();
    }

    @Override
    @Transactional(readOnly = true)
    public long countTotalLivres() {
        return livreRepository.count();
    }

    @Override
    @Transactional(readOnly = true)
    public long countLivresDisponibles() {
        return livreRepository.countLivresDisponibles();
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {
        return livreRepository.findAllCategories();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LivreDTO> getLivresPopulaires(Pageable pageable) {
        log.debug("Récupération des livres populaires");
        return livreRepository.findPopularLivres(pageable)
                .map(livreMapper::toDto);
    }
}