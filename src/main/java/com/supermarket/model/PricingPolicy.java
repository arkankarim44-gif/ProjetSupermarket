package com.supermarket.pricing;

/**
 * Interface (= contrat) pour les politiques de prix par catégorie.
 * Toute classe qui implémente cette interface DOIT fournir une méthode applyPolicy.
 * 
 * En Python l'équivalent serait une classe abstraite avec @abstractmethod.
 */
public interface PricingPolicy {
    
    /**
     * Applique la politique de prix sur un prix unitaire.
     * Renvoie le prix après remise.
     */
    double applyPolicy(double originalPrice);
}