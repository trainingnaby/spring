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

	// TODO 2.1 : ajouter les trois signatures (le service les appelle au TODO 2.2) :
	//  - findByNumeroFiscal(String numeroFiscal)                : List<Duplicata>
	//  - countByMontantGreaterThan(int montant)                 : long
	//  - findByAnneeAndMontantGreaterThan(Year annee, int montant) : List<Duplicata>

	// ---------- Exercice 3 : @Query ----------

	// TODO 3.1 : ecrire en JPQL (@Query + @Param) : rechercherParMontant(int montant) retourne
	// les duplicatas dont le montant est strictement superieur a :montant (List<Duplicata>)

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
