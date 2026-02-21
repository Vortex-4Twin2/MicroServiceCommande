package tn.esprit_twin.commande.entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "commandes")
public class Commande {

    @Id
    private String id;

    private String clientId;              // Identifiant du client
    private double total;                 // Montant total
    private String statut;                // "En cours", "Livrée", "Annulée"
    private Date dateCommande;            // Date de création
    private String adresseLivraison;      // Adresse de livraison
    private String modePaiement;          // Mode de paiement
}