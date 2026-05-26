package com.supermarket.payment;

/**
 * Représente le résultat d'une tentative de paiement.
 * 
 * Une "enum" (énumération) est un type Java qui n'accepte
 * qu'un nombre fixe de valeurs prédéfinies.
 * 
 * Les 4 valeurs sont imposées par le sujet
 * (commande CLI simulatePayment).
 * 
 * Équivalent Python : from enum import Enum
 *                     class PaymentResult(Enum):
 *                         SUCCESS = ...
 */
public enum PaymentResult {
    SUCCESS,              // paiement validé
    INSUFFICIENT_FUNDS,   // pas assez d'argent sur le compte
    PIN_WRONG,            // PIN incorrect
    AUTH_DENIED           // refus générique de la banque
}