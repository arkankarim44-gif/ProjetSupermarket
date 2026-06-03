package com.supermarket.pricing;

/**
 * Interface (contrat) pour les politiques de prix par catégorie d'articles.
 * 
 * Implémente le pattern STRATEGY pour répondre aux exigences R6 et R6b :
 * - R6 : appliquer des réductions spécifiques à des catégories d'articles
 *        (ex: -10% sur fruits et légumes, -5% sur produits laitiers)
 * - R6b : permettre l'ajout de nouveaux types de politiques sans modifier
 *         le code existant (principe Open/Closed)
 */
public interface PricingPolicy {

    /**
     * Applique la politique sur un prix unitaire.
     */
    double applyPolicy(double originalPrice);

    /**
     * Renvoie une description courte de la politique (ex: "-10%").
     */
    String getName();
}