package tn.esprit_twin.commande.services;

import tn.esprit_twin.commande.dto.ChatRequest;
import tn.esprit_twin.commande.dto.ChatResponse;
import tn.esprit_twin.commande.entities.Commande;
import tn.esprit_twin.commande.repositories.CommandeRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ChatService {

    @Autowired
    private CommandeRepository commandeRepository;

    public ChatResponse handleMessage(ChatRequest request) {
        String message = request.getMessage().toLowerCase().trim();
        String reply = processMessage(message, request.getClientId());
        ChatResponse response = new ChatResponse();
        response.setReply(reply);
        return response;
    }

    private String processMessage(String message, String clientId) {

        // ── Salutations ──────────────────────────────────────────────
        if (matches(message, "bonjour", "salut", "hello", "bonsoir", "salam", "hi")) {
            return "Bonjour ! Je suis l'assistant de gestion des commandes. Comment puis-je vous aider ?\n\n" +
                    "Voici ce que je sais faire :\n" +
                    "• Afficher toutes les commandes\n" +
                    "• Chercher une commande par ID\n" +
                    "• Lister les commandes par statut\n" +
                    "• Donner des statistiques globales";
        }

        // ── Aide ─────────────────────────────────────────────────────
        if (matches(message, "aide", "help", "que sais-tu", "que peux-tu", "commandes disponibles", "fonctions")) {
            return "Voici ce que je peux faire :\n\n" +
                    "📋 **Lister** : « montre toutes les commandes »\n" +
                    "🔍 **Chercher** : « cherche commande #ABC123 »\n" +
                    "📊 **Statistiques** : « stats » ou « statistiques »\n" +
                    "⏳ **Par statut** : « commandes en attente »\n" +
                    "✅ **Confirmées** : « commandes confirmées »\n" +
                    "🚚 **Livrées** : « commandes livrées »\n" +
                    "❌ **Annulées** : « commandes annulées »\n" +
                    "📦 **En cours** : « commandes en cours »";
        }

        // ── Statistiques ──────────────────────────────────────────────
        if (matches(message, "stat", "statistique", "résumé", "resume", "total", "combien", "nombre")) {
            return buildStats();
        }

        // ── Toutes les commandes ──────────────────────────────────────
        if (matches(message, "toutes", "tous", "liste", "affiche", "montre", "voir tout", "all")) {
            List<Commande> all = commandeRepository.findAll();
            if (all.isEmpty()) return "Aucune commande enregistrée pour le moment.";
            return formatCommandeList(all, "Toutes les commandes (" + all.size() + ")");
        }

        // ── Chercher par ID ───────────────────────────────────────────
        if (matches(message, "cherche", "trouve", "recherche", "id", "#")) {
            String id = extractId(message);
            if (id == null) return "Veuillez préciser l'ID de la commande.\nExemple : « cherche commande #abc123 »";
            Optional<Commande> found = commandeRepository.findById(id);
            if (found.isEmpty()) return "❌ Aucune commande trouvée avec l'ID : " + id;
            return formatSingleCommande(found.get());
        }

        // ── Par statut ────────────────────────────────────────────────
        if (matches(message, "en attente", "attente")) {
            return buildStatutResponse("En attente");
        }
        if (matches(message, "confirmée", "confirmee", "confirmé", "confirme")) {
            return buildStatutResponse("Confirmée");
        }
        if (matches(message, "en cours", "cours")) {
            return buildStatutResponse("En cours");
        }
        if (matches(message, "livrée", "livree", "livré", "livre", "livrées")) {
            return buildStatutResponse("Livrée");
        }
        if (matches(message, "annulée", "annulee", "annulé", "annule", "annulées")) {
            return buildStatutResponse("Annulée");
        }

        // ── Commandes récentes ────────────────────────────────────────
        if (matches(message, "récent", "recente", "dernier", "dernière", "nouveau", "nouvelle")) {
            List<Commande> all = commandeRepository.findAll();
            if (all.isEmpty()) return "Aucune commande enregistrée.";
            // Prendre les 5 dernières
            List<Commande> recentes = all.subList(Math.max(0, all.size() - 5), all.size());
            return formatCommandeList(recentes, "5 dernières commandes");
        }

        // ── Revenus / total ───────────────────────────────────────────
        if (matches(message, "revenu", "chiffre", "montant", "argent", "dinar", "dt")) {
            List<Commande> all = commandeRepository.findAll();
            double total = all.stream()
                    .filter(c -> !"Annulée".equals(c.getStatut()))
                    .mapToDouble(c -> c.getTotal())
                    .sum();
            long count = all.stream().filter(c -> !"Annulée".equals(c.getStatut())).count();
            return String.format("💰 Revenus totaux (hors annulées)\n\n" +
                            "Montant total : %.2f DT\n" +
                            "Nombre de commandes : %d\n" +
                            "Moyenne par commande : %.2f DT",
                    total, count, count > 0 ? total / count : 0);
        }

        // ── Au revoir ─────────────────────────────────────────────────
        if (matches(message, "merci", "bye", "au revoir", "bonne journée", "ciao")) {
            return "À bientôt ! N'hésitez pas à revenir si vous avez besoin d'informations sur les commandes. 👋";
        }

        // ── Fallback ──────────────────────────────────────────────────
        return "Je n'ai pas compris votre demande. Tapez « aide » pour voir ce que je sais faire.";
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private boolean matches(String message, String... keywords) {
        for (String kw : keywords) {
            if (message.contains(kw)) return true;
        }
        return false;
    }

    private String extractId(String message) {
        // Cherche après # ou "id" ou "commande"
        String[] parts = message.split("\\s+");
        for (String part : parts) {
            String clean = part.replace("#", "").replace(":", "").trim();
            if (clean.length() >= 5 && !isKeyword(clean)) return clean;
        }
        return null;
    }

    private boolean isKeyword(String word) {
        return List.of("cherche", "trouve", "recherche", "commande", "id", "la", "le").contains(word);
    }

    private String buildStats() {
        List<Commande> all = commandeRepository.findAll();
        if (all.isEmpty()) return "Aucune commande en base de données.";

        long enAttente  = all.stream().filter(c -> "En attente".equals(c.getStatut())).count();
        long confirmees = all.stream().filter(c -> "Confirmée".equals(c.getStatut())).count();
        long enCours    = all.stream().filter(c -> "En cours".equals(c.getStatut())).count();
        long livrees    = all.stream().filter(c -> "Livrée".equals(c.getStatut())).count();
        long annulees   = all.stream().filter(c -> "Annulée".equals(c.getStatut())).count();
        double revenue  = all.stream()
                .filter(c -> !"Annulée".equals(c.getStatut()))
                .mapToDouble(c -> c.getTotal())
                .sum();

        return String.format(
                "📊 Statistiques des commandes\n\n" +
                        "Total : %d commandes\n" +
                        "⏳ En attente  : %d\n" +
                        "✅ Confirmées  : %d\n" +
                        "📦 En cours    : %d\n" +
                        "🚚 Livrées     : %d\n" +
                        "❌ Annulées    : %d\n\n" +
                        "💰 Revenus (hors annulées) : %.2f DT",
                all.size(), enAttente, confirmees, enCours, livrees, annulees, revenue
        );
    }

    private String buildStatutResponse(String statut) {
        List<Commande> list = commandeRepository.findByStatut(statut);
        if (list.isEmpty()) return "Aucune commande avec le statut « " + statut + " ».";
        return formatCommandeList(list, "Commandes « " + statut + " » (" + list.size() + ")");
    }

    private String formatCommandeList(List<Commande> list, String titre) {
        StringBuilder sb = new StringBuilder();
        sb.append(titre).append("\n\n");
        for (Commande c : list) {
            sb.append("• #").append(shortId(c.getId()))
                    .append(" | Client: ").append(c.getClientId())
                    .append(" | ").append(c.getTotal()).append(" DT")
                    .append(" | ").append(c.getStatut())
                    .append("\n");
        }
        return sb.toString().trim();
    }

    private String formatSingleCommande(Commande c) {
        return String.format(
                "📋 Détail commande #%s\n\n" +
                        "ID complet   : %s\n" +
                        "Client       : %s\n" +
                        "Total        : %.2f DT\n" +
                        "Statut       : %s\n" +
                        "Adresse      : %s\n" +
                        "Paiement     : %s\n" +
                        "Date         : %s",
                shortId(c.getId()),
                c.getId(),
                c.getClientId(),
                c.getTotal(),
                c.getStatut(),
                c.getAdresseLivraison() != null ? c.getAdresseLivraison() : "Non renseignée",
                c.getModePaiement() != null ? c.getModePaiement() : "Non renseigné",
                c.getDateCommande() != null ? c.getDateCommande().toString() : "Non renseignée"
        );
    }

    private String shortId(String id) {
        return id != null && id.length() > 6 ? id.substring(0, 6) : id;
    }
}