package com.supermarket.model;

/**
 * Caissier du supermarché.
 * Hérite de User. Pas d'attribut supplémentaire pour l'instant.
 */
public class Cashier extends User {

    public Cashier(String firstName, String lastName, String username, String password) {
        super(firstName, lastName, username, password);
    }

    @Override
    public String getRole() {
        return "cashier";
    }

    @Override
    public String toString() {
        return "Cashier " + firstName + " " + lastName;
    }
}