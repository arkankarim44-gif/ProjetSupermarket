package com.supermarket.model;

/**
 * Représente un article vendu au supermarché.
 * Exemple : lait, pomme, steak.
 */
public class Item {

    // ===== ATTRIBUTS (équivalent des attributs de classe en Python) =====
    // 'private' = accessible uniquement dans cette classe (encapsulation)
    // En Python on mettrait juste self.name, ici on doit déclarer le type
    
    private String name;           // équivalent Python : self.name (str)
    private Category category;     // une référence vers un objet Category
    private double unitPrice;      // double = nombre à virgule (équivalent float)
    private double weight;         // poids en kg
    private int stock;             // quantité en stock (entier)


    // ===== CONSTRUCTEUR =====
    // En Python : def __init__(self, name, category, ...)
    // En Java : une méthode qui porte le MÊME NOM que la classe
    // Pas de mot-clé "def", pas de "self" ; on utilise "this" à la place

    public Item(String name, Category category, double unitPrice, double weight, int stock) {
        this.name = name;           // "this" = équivalent de "self"
        this.category = category;
        this.unitPrice = unitPrice;
        this.weight = weight;
        this.stock = stock;
    }


    // ===== GETTERS =====
    // En Python on accède directement à self.name
    // En Java, on garde les attributs privés et on expose des "getters"
    // Convention : getXxx() pour lire, setXxx() pour modifier

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public double getUnitPrice() {
        return unitPrice;
    }

    public double getWeight() {
        return weight;
    }

    public int getStock() {
        return stock;
    }


    // ===== SETTERS (uniquement pour ce qui peut changer) =====
    // Le nom ne change pas, la catégorie non plus → pas de setter
    // Le prix peut changer → setter
    // Le stock change tout le temps → setter + méthodes utilitaires

    public void setUnitPrice(double unitPrice) {
        this.unitPrice = unitPrice;
    }


    // ===== MÉTHODES MÉTIER =====
    // Méthodes utiles pour manipuler le stock proprement

    /**
     * Diminue le stock de la quantité donnée (lors d'une vente).
     * Lance une exception si on n'a pas assez de stock.
     */
    public void decreaseStock(int quantity) {
        if (quantity > stock) {
            throw new IllegalArgumentException(
                "Stock insuffisant pour " + name + " (demandé : " + quantity + ", disponible : " + stock + ")"
            );
        }
        stock -= quantity;   // équivalent de stock = stock - quantity
    }

    /**
     * Augmente le stock (lors d'un réapprovisionnement).
     */
    public void increaseStock(int quantity) {
        stock += quantity;
    }


    // ===== MÉTHODE toString =====
    // Équivalent du __str__ de Python
    // Java l'appelle automatiquement quand on fait System.out.println(monItem)

    @Override
    public String toString() {
        return name + " (" + category.getName() + ") - " + unitPrice + "€ - stock: " + stock;
    }
}