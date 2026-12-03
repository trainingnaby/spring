package com.formation.repository;

import java.util.List;

import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.formation.domain.DuplicataDocument;

// Meme principe que JpaRepository : save, findById, findAll, count, deleteById...
public interface DuplicataElasticRepository extends ElasticsearchRepository<DuplicataDocument, Long> {

	// ---------- Exercice 3 : methodes derivees ----------

	List<DuplicataDocument> findByNumeroFiscal(String numeroFiscal);

	List<DuplicataDocument> findByMontantGreaterThan(int montant);

	// ---------- Exercice 3 : requete personnalisee (JSON Elasticsearch, ?0 = 1er parametre) ----------

	@Query("""
			{
			  "range": {
			    "montant": {
			      "gt": ?0
			    }
			  }
			}
			""")
	List<DuplicataDocument> rechercherParMontant(int montant);

}
