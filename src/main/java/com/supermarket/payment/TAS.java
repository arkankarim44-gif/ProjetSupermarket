package com.supermarket.payment;

import java.util.HashMap;
import java.util.Map;

/**
 * Transaction Authorisation System (TAS).
 * 
 * Simule le système d'autorisation bancaire (section 2.6 du sujet).
 * 
 * Rôle :
 * - Maintenir une "base de données" interne des cartes bancaires connues (cartes émises par la banque).
 * - Recevoir des demandes d'autorisation de paiement de la part des POS.
 * - Vérifier la disponibilité des fonds.
 * - Effectuer la transaction (débit du compte) en cas d'autorisation.
 * - Retourner un PaymentResult détaillé (SUCCESS, INSUFFICIENT_FUNDS, AUTH_DENIED).
 * 
 * Choix de design (Décision 6) :
 * Le TAS contient lui-même la collection des cartes (Map cardNumber -> BankCard),
 * ce qui permet de simuler une vraie banque et de gérer le cas "carte inconnue".
 */
public class TAS {

    // "Base de données" interne des cartes connues de la banque.
    // Clé : numéro de carte. Valeur : objet BankCard.
    private Map<String, BankCard> knownCards;

    public TAS() {
        this.knownCards = new HashMap<>();
    }

    // ============================================================
    // GESTION DES CARTES (côté banque)
    // ============================================================

    /**
     * Enregistre une nouvelle carte auprès du TAS.
     * (Utilisé lors du setup et de l'enregistrement d'un client.)
     */
    public void registerCard(BankCard card) {
        knownCards.put(card.getCardNumber(), card);
    }

    /**
     * Vérifie si le TAS connaît une carte avec ce numéro.
     */
    public boolean isCardRegistered(String cardNumber) {
        return knownCards.containsKey(cardNumber);
    }

    /**
     * Renvoie la carte associée à un numéro, ou null si inconnue.
     * Méthode utilitaire interne (utile pour le POS lors de la vérification PIN).
     */
    public BankCard getCard(String cardNumber) {
        return knownCards.get(cardNumber);
    }

    // ============================================================
    // AUTORISATION DE TRANSACTION (cœur du TAS)
    // ============================================================

    /**
     * Traite une demande d'autorisation de transaction.
     * 
     * Étapes :
     * 1. Vérifier que la carte est connue de la banque
     * 2. Vérifier que le solde est suffisant
     * 3. Si OK : débiter la carte et retourner SUCCESS
     * 4. Sinon : retourner la raison du refus (INSUFFICIENT_FUNDS ou AUTH_DENIED)
     * 
     * @param cardNumber numéro de la carte à débiter
     * @param amount     montant à débiter
     * @return un PaymentResult détaillé
     */
    public PaymentResult authorizeTransaction(String cardNumber, double amount) {

        // 1. Carte connue ?
        BankCard card = knownCards.get(cardNumber);
        if (card == null) {
            return PaymentResult.AUTH_DENIED;   // carte inconnue de la banque
        }

        // 2. Solde suffisant ?
        if (card.getBalance() < amount) {
            return PaymentResult.INSUFFICIENT_FUNDS;
        }

        // 3. Tout est OK : on effectue la transaction
        card.debit(amount);
        return PaymentResult.SUCCESS;
    }
}