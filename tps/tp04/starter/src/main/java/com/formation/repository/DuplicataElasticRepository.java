package com.formation.repository;

// TODO 1.4 : faire etendre ElasticsearchRepository<DuplicataDocument, Long> a cette interface (aucune implementation a ecrire)
//
// Exercice 3 :
// TODO 3.1 : ajouter deux methodes derivees : findByNumeroFiscal(String numeroFiscal) et
//            findByMontantGreaterThan(int montant), qui retournent List<DuplicataDocument>
// TODO 3.2 : ajouter rechercherParMontant(int montant) avec @Query (annotation d'Elasticsearch) et une requete
//            JSON de type "range" sur montant : { "range": { "montant": { "gt": ?0 } } }
public interface DuplicataElasticRepository {

}
