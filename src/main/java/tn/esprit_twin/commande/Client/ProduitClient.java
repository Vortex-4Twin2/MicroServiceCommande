package tn.esprit_twin.commande.Client;

import tn.esprit_twin.commande.dto.ProduitDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import tn.esprit_twin.commande.FeignConfig.FeignConfig;

import java.util.List;

@FeignClient(name = "MicroserviceProduits", configuration = FeignConfig.class)
public interface ProduitClient {

    // Récupérer tous les produits
    @GetMapping("/products")
    List<ProduitDTO> getAllProducts();

    // Récupérer un produit par ID
    @GetMapping("/products/{id}")
    ProduitDTO getProductById(@PathVariable("id") Long id);

    // Vérifier si un produit existe (utile avant de créer une commande)
    @GetMapping("/products/exists/{id}")
    Boolean checkProductExists(@PathVariable("id") Long id);

    // Rechercher par catégorie
    @GetMapping("/products/search")
    List<ProduitDTO> getProductsByCategory(@RequestParam("category") String category);
}