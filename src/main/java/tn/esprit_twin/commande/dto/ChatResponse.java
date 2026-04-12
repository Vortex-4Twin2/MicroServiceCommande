package tn.esprit_twin.commande.dto;

import lombok.Data;

@Data
public class ChatResponse {
    private String reply;
    private String model;
}