package com.supermarket.payment;

/**
 * Représente une carte bancaire.
 * 
 * Choix de design : cette classe est volontairement un simple
 * "support de données" (numéro, PIN, solde). Les vérifications
 * de transaction (PIN, solde) sont déléguées au TAS, conformément
 * à la section 2.6 du sujet qui attribue ces responsabilités au TAS.
 */
public class BankCard {

    private String cardNumber;   // numéro unique de la carte
    private String pin;          // code PIN (en clair pour simplifier ; en vrai ce serait chiffré)
    private double balance;      // solde du compte associé

    /**
     * Constructeur.
     */
    public BankCard(String cardNumber, String pin, double balance) {
        this.cardNumber = cardNumber;
        this.pin = pin;
        this.balance = balance;
    }

    // ===== Getters =====
    public String getCardNumber() {
        return cardNumber;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Vérifie si le PIN donné correspond.
     * Pourquoi pas un simple getPin() ? Pour ne jamais exposer le PIN
     * à l'extérieur (bonne pratique de sécurité). On répond juste
     * "oui ou non" à une comparaison.
     */
    public boolean checkPin(String candidatePin) {
        return this.pin.equals(candidatePin);
        // rappel : en Java, comparer des String avec .equals(), JAMAIS avec ==
    }

    /**
     * Débite la carte du montant donné.
     * Suppose que les vérifications de solde ont déjà été faites par le TAS.
     */
    public void debit(double amount) {
        this.balance -= amount;
    }

    /**
     * Crédite la carte du montant donné (pour les tests / remboursements).
     */
    public void credit(double amount) {
        this.balance += amount;
    }

    @Override
    public String toString() {
        return "Card " + cardNumber + " (balance: " + balance + "€)";
    }
}
