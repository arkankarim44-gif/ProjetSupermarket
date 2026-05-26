package com.supermarket.model;

import com.supermarket.pricing.PricingPolicy;
// ^ on importe PricingPolicy depuis le package pricing
// (l'équivalent du "from pricing import PricingPolicy" en Python)

/**
 * Représente une catégorie d'articles (fruits, viande, etc.)
 * Une catégorie peut avoir une politique de prix (ex: -10% sur tous les fruits)
 */
public class Category {

    private String name;
    private PricingPolicy pricingPolicy;   // peut être null si pas de remise sur la catégorie

    /**
     * Constructeur avec politique de prix.
     */
    public Category(String name, PricingPolicy pricingPolicy) {
        this.name = name;
        this.pricingPolicy = pricingPolicy;
    }

    /**
     * Constructeur sans politique de prix (= pas de remise par défaut).
     * En Java, on peut avoir plusieurs constructeurs (surcharge / overloading).
     * Celui-ci appelle l'autre avec null.
     */
    public Category(String name) {
        this(name, null);   // "this(...)" appelle un autre constructeur de la même classe
    }

    // ===== Getters =====
    public String getName() {
        return name;
    }

    public PricingPolicy getPricingPolicy() {
        return pricingPolicy;
    }

    // ===== Setter (le manager peut changer la politique à tout moment) =====
    public void setPricingPolicy(PricingPolicy pricingPolicy) {
        this.pricingPolicy = pricingPolicy;
    }

    @Override
    public String toString() {
        return name;
    }
}