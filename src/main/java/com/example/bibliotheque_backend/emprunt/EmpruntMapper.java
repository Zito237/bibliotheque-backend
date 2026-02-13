package com.example.bibliotheque_backend.emprunt;

import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.livre.LivreMapper;
import com.example.bibliotheque_backend.membre.Membre;
import com.example.bibliotheque_backend.membre.MembreMapper;
import org.mapstruct.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {LivreMapper.class, MembreMapper.class})
public interface EmpruntMapper {

    EmpruntMapper INSTANCE = Mappers.getMapper(EmpruntMapper.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "livre", ignore = true)
    @Mapping(target = "membre", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    Emprunt toEntity(EmpruntDTO dto);

    @Mapping(target = "livreId", source = "livre.id")
    @Mapping(target = "membreId", source = "membre.id")
    @Mapping(target = "livre", source = "livre")
    @Mapping(target = "membre", source = "membre")
    @Mapping(target = "livreTitre", source = "livre.titre")
    @Mapping(target = "livreAuteur", source = "livre.auteur")
    @Mapping(target = "membreNomComplet", expression = "java(emprunt.getMembre().getNomComplet())")
    @Mapping(target = "membreEmail", source = "membre.email")
    EmpruntDTO toDto(Emprunt emprunt);

    List<EmpruntDTO> toDtoList(List<Emprunt> emprunts);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "livre", ignore = true)
    @Mapping(target = "membre", ignore = true)
    @Mapping(target = "dateEmprunt", ignore = true)
    @Mapping(target = "dateRetourPrevue", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(@MappingTarget Emprunt entity, EmpruntDTO dto);

    default Emprunt toEntityWithRelations(EmpruntDTO dto, Livre livre, Membre membre) {
        if (dto == null) {
            return null;
        }

        Emprunt emprunt = toEntity(dto);
        emprunt.setLivre(livre);
        emprunt.setMembre(membre);

        return emprunt;
    }
}