package tn.esprit_twin.commande.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CommandeDTO {

    private String id;
    private String clientId;
    private double total;
    private String adresseLivraison;
}