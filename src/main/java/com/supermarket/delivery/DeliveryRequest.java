package com.supermarket.delivery;

/**
 * Représente une demande de livraison à domicile (R7).
 * 
 * Encapsule les informations renseignées par le client au moment 
 * de demander une livraison. Le poids et le total des achats ne sont 
 * pas dans cette classe : ils seront fournis au calculateur au 
 * moment du checkout (ils dépendent du panier qui peut évoluer).
 * 
 * Choix de design : une classe dédiée plutôt qu'un simple champ 
 * "deliveryAddress" dans Customer. Permet (a) de gérer le cas où 
 * le client veut être livré à une autre adresse que la sienne, 
 * (b) de préparer l'extension R10 (créneaux 2h horaires).
 */
public class DeliveryRequest {

    private String address;     // adresse de livraison
    private double distanceKm;  // distance entre le magasin et l'adresse, en km

    public DeliveryRequest(String address, double distanceKm) {
        if (distanceKm < 0) {
            throw new IllegalArgumentException(
                "La distance ne peut pas être négative : " + distanceKm
            );
        }
        this.address = address;
        this.distanceKm = distanceKm;
    }

    // ===== Getters =====
    public String getAddress() {
        return address;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    @Override
    public String toString() {
        return "Livraison à '" + address + "' (" + distanceKm + " km)";
    }
}
