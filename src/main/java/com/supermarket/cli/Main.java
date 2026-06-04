package com.supermarket.cli;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        CommandInterpreter interpreter = new CommandInterpreter();

        System.out.println("Supermarket CLUI started");

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();

            // Sécurité : on nettoie les espaces et on gère les deux écritures (exit et exit <>)
            String cleanedLine = line.trim();

            if (cleanedLine.equalsIgnoreCase("exit") || cleanedLine.equalsIgnoreCase("exit <>")) {
                System.out.println("Fermeture du système de caisse. Au revoir !");
                scanner.close();
                
                // FORCE l'arrêt immédiat de la JVM, détruit les threads de fond et libère la console
                System.exit(0); 
            }

            // Si ce n'est pas un exit, on laisse l'interpréteur gérer la commande
            interpreter.execute(line);
        }
    }
}
