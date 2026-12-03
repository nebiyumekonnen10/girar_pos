package com.pluralsight.ui.console;

import java.util.NoSuchElementException;

public class ConsoleApp {

    private final ConsoleInput input;

    public ConsoleApp(ConsoleInput input) {
        this.input = input;
    }

    // Keep displaying the home screen until the user exits
    public void run() {

        try {

            boolean running = true;

            while (running) {

                displayHomeScreen();

                int choice = input.readInt(
                        "Select an option: ", 0, 1);

                switch (choice) {

                    case 1:
                        startNewOrder();
                        break;

                    case 0:
                        running = false;
                        break;
                }
            }

        } catch (NoSuchElementException e) {

            System.out.println("\nInput closed.");
        }

        System.out.println("\nThank you for visiting Girar!");
    }

    private void displayHomeScreen() {

        System.out.println();
        System.out.println("================================");
        System.out.println("           GIRAR POS");
        System.out.println("================================");
        System.out.println("Welcome to Girar!");
        System.out.println();
        System.out.println("1. New Order");
        System.out.println("0. Exit");
        System.out.println();
    }

    private void startNewOrder() {

        System.out.println("\nStarting a new order...");
    }
}