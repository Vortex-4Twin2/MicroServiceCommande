package tn.esprit_twin.commande.repositories;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.stereotype.Repository;
import tn.esprit_twin.commande.entities.Commande;

import java.util.Date;
import java.util.List;

@Repository
public interface CommandeRepository extends MongoRepository<Commande, String> {

    List<Commande> findByClientId(String clientId);
    List<Commande> findByStatut(String statut);

    Page<Commande> findAll(Pageable pageable);
    Page<Commande> findByClientId(String clientId, Pageable pageable);
    Page<Commande> findByStatut(String statut, Pageable pageable);
    Page<Commande> findByClientIdAndStatut(String clientId, String statut, Pageable pageable);
    Page<Commande> findByTotalBetween(Double min, Double max, Pageable pageable);
    Page<Commande> findByDateCommandeBetween(Date debut, Date fin, Pageable pageable);
    Page<Commande> findByModePaiement(String modePaiement, Pageable pageable);

    @Query("{ $or: [ " +
            "{ 'adresseLivraison': { $regex: ?0, $options: 'i' } }, " +
            "{ 'clientId':         { $regex: ?0, $options: 'i' } }, " +
            "{ 'statut':           { $regex: ?0, $options: 'i' } }, " +
            "{ 'modePaiement':     { $regex: ?0, $options: 'i' } } " +
            "] }")
    Page<Commande> searchByText(String keyword, Pageable pageable);

    long countByStatut(String statut);
}