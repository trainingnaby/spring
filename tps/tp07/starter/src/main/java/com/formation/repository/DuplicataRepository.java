package com.formation.repository;

import java.time.Year;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.formation.domain.Duplicata;

// Exercice 1 : methodes heritees de JpaRepository : save, findById, findAll, count, deleteById...
public interface DuplicataRepository extends JpaRepository<Duplicata, Long> {

	// ---------- Exercice 2 : methodes derivees ----------

	List<Duplicata> findByNumeroFiscal(String numeroFiscal);

	long countByMontantGreaterThan(int montant);

	List<Duplicata> findByAnneeAndMontantGreaterThan(Year annee, int montant);

	// ---------- Exercice 3 : @Query ----------

	// JPQL : on utilise le nom de l'entite et de ses attributs
	@Query("""
			SELECT d FROM Duplicata d
			WHERE d.montant > :montant
			""")
	List<Duplicata> rechercherParMontant(@Param("montant") int montant);

	// SQL natif : nom de la table et des colonnes du schema genere
	@Query(value = """
			SELECT * FROM duplicata
			WHERE montant > :montant
			""", nativeQuery = true)
	List<Duplicata> rechercherNative(@Param("montant") int montant);

	// Modification (retourne le nombre de lignes modifiees) : montree par le formateur
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			UPDATE Duplicata d
			SET d.montant = :montant
			WHERE d.id = :id
			""")
	int modifierMontant(@Param("id") long id, @Param("montant") int montant);

}
