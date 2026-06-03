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

            if (line.equals("exit")) {
                break;
            }

            interpreter.execute(line);
        }

        scanner.close();
    }
}
