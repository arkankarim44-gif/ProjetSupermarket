package com.supermarket.model;

import com.supermarket.discount.DiscountPlan;
import com.supermarket.discount.NormalPlan;
import com.supermarket.payment.BankCard;

/**
 * Client du supermarché.
 * Hérite de User et ajoute : adresse, plan de fidélité, carte bancaire, ID numérique.
 */
public class Customer extends User {
    // ^^^^^^^ "extends" = héritage (équivalent Python : class Customer(User):)

    // Compteur statique pour générer des IDs uniques
    // 'static' = appartient à la classe et non à une instance
    private static int idCounter = 1000;

    private int numericalId;
    private String address;
    private DiscountPlan plan;       // pattern Strategy : plan interchangeable !
    private BankCard bankCard;

    /**
     * Constructeur.
     * On appelle d'abord super(...) pour initialiser les attributs hérités de User.
     */
    public Customer(String firstName, String lastName, String username, String address, String password) {
        super(firstName, lastName, username, password);
        // ^ super(...) = appelle le constructeur de la classe parente
        //   (équivalent Python : super().__init__(...))
        this.numericalId = idCounter++;   // attribue un ID unique et incrémente le compteur
        this.address = address;
        this.plan = new NormalPlan();     // par défaut, plan "normal" (sans remise)
    }

    // ===== Getters =====
    public int getNumericalId() { return numericalId; }
    public String getAddress() { return address; }
    public DiscountPlan getPlan() { return plan; }
    public BankCard getBankCard() { return bankCard; }

    // ===== Setters (ce qui peut changer) =====
    public void setPlan(DiscountPlan plan) { this.plan = plan; }
    public void setBankCard(BankCard bankCard) { this.bankCard = bankCard; }

    /**
     * Implémentation OBLIGATOIRE de la méthode abstraite getRole()
     * définie dans la classe parente User.
     */
    @Override
    public String getRole() {
        return "customer";
    }

    @Override
    public String toString() {
        return firstName + " " + lastName + " (id=" + numericalId + ", plan=" + plan.getName() + ")";
    }
}