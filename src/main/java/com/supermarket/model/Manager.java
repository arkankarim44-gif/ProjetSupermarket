package com.supermarket.model;

/**
 * Manager du supermarché (le patron).
 * Hérite de User. Pas d'attribut supplémentaire pour l'instant.
 */
public class Manager extends User {

    public Manager(String firstName, String lastName, String username, String password) {
        super(firstName, lastName, username, password);
    }

    @Override
    public String getRole() {
        return "manager";
    }

    @Override
    public String toString() {
        return "Manager " + firstName + " " + lastName;
    }
}