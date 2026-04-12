package tn.esprit_twin.commande.dto;

import lombok.Data;

@Data
public class ChatRequest {
    private String message;
    private String clientId;
}