package tn.esprit_twin.commande.dto;

// 🆕 NOUVEAU FICHIER - DTO pour recevoir les critères de filtrage depuis le frontend
// Utilisé par le endpoint POST /api/commandes/filter
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.util.Date;

@Data
public class CommandeFilter {

    // 🆕 Filtre par identifiant client
    private String clientId;

    // 🆕 Filtre par statut : "En cours", "Livrée", "Annulée"
    private String statut;

    // 🆕 Filtre par montant minimum
    private Double totalMin;

    // 🆕 Filtre par montant maximum
    private Double totalMax;

    // 🆕 Filtre par mode de paiement : "carte", "espèces", etc.
    private String modePaiement;

    // 🆕 Filtre par adresse (recherche partielle insensible à la casse)
    private String adresseLivraison;

    // 🆕 Filtre par date de début de commande
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private Date dateDebut;

    // 🆕 Filtre par date de fin de commande
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private Date dateFin;

    // 🆕 Mot-clé libre pour la recherche full-text (optionnel ici, utilisé dans /search)
    private String searchText;
}