package com.supermarket.cli;
import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CommandInterpreter interpreter = new CommandInterpreter();
        System.out.println("Supermarket CLUI started");
        
        // Chargement automatique du fichier de configuration (sujet section 4.2)
        File configFile = new File("my_supermarket.ini");
        if (configFile.exists()) {
            System.out.println("Chargement de la configuration : my_supermarket.ini");
            interpreter.execute("runTest my_supermarket.ini");
        } else {
            System.out.println("(Aucun fichier my_supermarket.ini trouvé)");
        }
        
        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();
            String cleanedLine = line.trim();
            if (cleanedLine.equalsIgnoreCase("exit") || cleanedLine.equalsIgnoreCase("exit <>")) {
                System.out.println("Fermeture du système de caisse. Au revoir !");
                scanner.close();
                System.exit(0); 
            }
            interpreter.execute(line);
        }
    }
}