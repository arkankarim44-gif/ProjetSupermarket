package com.supermarket.model;

/**
 * Classe abstraite parente de tous les utilisateurs du système.
 * "abstract" = on ne peut PAS faire "new User(...)" directement.
 * On doit créer un Customer, Cashier ou Manager.
 * 
 * En Python l'équivalent serait une classe avec ABC et @abstractmethod.
 */
public abstract class User {

    // 'protected' = accessible par cette classe ET ses classes filles
    // (équivalent du _attribut conventionnel en Python, mais imposé par le compilateur)
    protected String firstName;
    protected String lastName;
    protected String username;
    protected String password;

    /**
     * Constructeur de User.
     * Comme la classe est abstraite, ce constructeur sera appelé
     * via super(...) depuis les classes filles.
     */
    public User(String firstName, String lastName, String username, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.username = username;
        this.password = password;
    }

    // ===== Getters =====
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getUsername() { return username; }

    /**
     * Vérifie si le mot de passe donné correspond.
     * On ne fait PAS de getter sur password (sécurité).
     */
    public boolean checkPassword(String password) {
        return this.password.equals(password);
        // Important : en Java, on compare les String avec .equals() PAS avec ==
        // (== compare les références mémoire, .equals() compare le contenu)
    }

    /**
     * Méthode abstraite : chaque sous-classe DOIT l'implémenter.
     * Permettra de savoir quel type d'utilisateur on a (utile pour le CLI).
     */
    public abstract String getRole();
}