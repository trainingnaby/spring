package com.formation;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;
import org.springframework.data.rest.core.annotation.RestResource;

@RepositoryRestResource(path = "duplicatas", collectionResourceRel = "duplicatas")
public interface DuplicataRepository extends JpaRepository<Duplicata, Long> {

    @RestResource(path = "parNumeroFiscal", rel = "parNumeroFiscal")
    List<Duplicata> findByNumeroFiscal(@Param("numeroFiscal") String numeroFiscal);

    @RestResource(path = "montantSuperieur", rel = "montantSuperieur")
    List<Duplicata> findByMontantGreaterThan(@Param("min") Integer montant);

    @RestResource(path = "parAnnee", rel = "parAnnee")
    @Query("select d from Duplicata d where d.annee = :annee")
    List<Duplicata> rechercherParAnnee(@Param("annee") Integer annee);

    @RestResource(exported = false)
    List<Duplicata> findByAnnee(Integer annee);
}
