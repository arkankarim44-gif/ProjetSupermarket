package com.supermarket.payment;

/**
 * Point Of Sale (POS) — terminal de paiement physique du supermarché.
 * 
 * Implémente le scénario décrit en section 2.5 du sujet :
 * 1. Le client insère sa carte (= fournit son numéro de carte)
 * 2. Le POS demande le PIN
 * 3. Le POS vérifie LOCALEMENT le PIN (Décision 7)
 * 4. Si PIN OK, le POS contacte le TAS pour autoriser le paiement
 * 5. Le POS retourne le résultat final au caissier
 * 
 * Choix de design :
 * - Le POS détient une référence vers le TAS (composition).
 * - La vérification PIN est faite côté POS, pas côté TAS (Décision 7).
 * - Le résultat est un PaymentResult détaillé (Décision 8).
 */
public class POS {

    // Le TAS auquel ce POS se connecte pour autoriser les transactions.
    // En vrai, ce serait une connexion réseau sécurisée.
    private TAS tas;

    // Permet de forcer le résultat du prochain paiement (commande simulatePayment du CLI).
    // null = comportement normal, sinon = on retourne directement ce résultat sans rien vérifier.
    private PaymentResult forcedNextOutcome;

    public POS(TAS tas) {
        this.tas = tas;
        this.forcedNextOutcome = null;
    }

    /**
     * Force le résultat du prochain appel à processPayment (commande simulatePayment).
     * Utile pour les scénarios de test reproductibles.
     */
    public void simulateNextPayment(PaymentResult outcome) {
        this.forcedNextOutcome = outcome;
    }

    /**
     * Traite un paiement par carte.
     * 
     * @param cardNumber numéro de carte saisi
     * @param pin        code PIN saisi
     * @param amount     montant à débiter (= total de la facture)
     * @return le résultat final du paiement (SUCCESS ou raison de l'échec)
     */
    public PaymentResult processPayment(String cardNumber, String pin, double amount) {

        // Mode "simulation forcée" : on retourne directement le résultat prédéfini
        if (forcedNextOutcome != null) {
            PaymentResult outcome = forcedNextOutcome;
            forcedNextOutcome = null;   // on réinitialise pour le paiement suivant
            return outcome;
        }

        // 1. Vérification de l'existence de la carte (avant même de demander le PIN au TAS)
        BankCard card = tas.getCard(cardNumber);
        if (card == null) {
            return PaymentResult.AUTH_DENIED;   // carte inconnue : refus immédiat
        }

        // 2. Vérification LOCALE du PIN (Décision 7 : pas d'aller-retour TAS pour ça)
        if (!card.checkPin(pin)) {
            return PaymentResult.PIN_WRONG;
        }

        // 3. Le PIN est bon : on contacte le TAS pour l'autorisation finale
        return tas.authorizeTransaction(cardNumber, amount);
    }
}