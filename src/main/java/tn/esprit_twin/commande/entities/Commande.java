package tn.esprit_twin.commande.entities;

import lombok.Getter;
import lombok.Setter;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import lombok.ToString;
import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Document(collection = "commandes")
public class Commande {
    @Id
    private String id;
    private String clientId;
    private double total;
    private String statut;
    private Date dateCommande;
    private String adresseLivraison;
    private String modePaiement;
}