package com.example.bibliotheque_backend.livre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface LivreService {

    LivreDTO createLivre(LivreDTO livreDTO);

    LivreDTO updateLivre(Long id, LivreDTO livreDTO);

    LivreDTO getLivreById(Long id);

    LivreDTO getLivreByIsbn(String isbn);

    Page<LivreDTO> getAllLivres(Pageable pageable);

    Page<LivreDTO> searchLivres(String searchTerm, Pageable pageable);

    Page<LivreDTO> searchLivresAvancee(String titre, String auteur, String categorie, Boolean disponible, Pageable pageable);

    Page<LivreDTO> getLivresByCategorie(String categorie, Pageable pageable);

    Page<LivreDTO> getLivresByDisponible(Boolean disponible, Pageable pageable);

    void deleteLivre(Long id);

    String uploadCover(Long id, MultipartFile file);

    boolean isLivreDisponible(Long id);

    long countTotalLivres();

    long countLivresDisponibles();

    List<String> getAllCategories();

    Page<LivreDTO> getLivresPopulaires(Pageable pageable);
}
