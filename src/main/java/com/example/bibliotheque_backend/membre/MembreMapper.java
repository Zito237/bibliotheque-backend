package com.example.bibliotheque_backend.membre;

import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface MembreMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "emprunts", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "penalitesTotal", ignore = true)
    Membre toEntity(MembreDTO dto);

    @Mapping(target = "nomComplet", expression = "java(membre.getNomComplet())")
    @Mapping(target = "nombreEmpruntsEnCours", expression = "java(membre.getNombreEmpruntsEnCours())")
    @Mapping(target = "nombreEmpruntsEnRetard", expression = "java(membre.getNombreEmpruntsEnRetard())")
    @Mapping(target = "nombreReservationsActives", expression = "java(membre.getNombreReservationsActives())")
    @Mapping(target = "peutEmprunter", expression = "java(membre.peutEmprunter())")
    MembreDTO toDto(Membre membre);

    List<MembreDTO> toDtoList(List<Membre> membres);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "numero", ignore = true)
    @Mapping(target = "dateInscription", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "emprunts", ignore = true)
    @Mapping(target = "reservations", ignore = true)
    @Mapping(target = "penalitesTotal", ignore = true)
    void updateEntity(@MappingTarget Membre entity, MembreDTO dto);
}