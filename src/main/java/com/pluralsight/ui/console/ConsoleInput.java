
package com.pluralsight.ui.console;

import java.util.Scanner;

public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    // Read a number within the allowed range
    public int readInt(String prompt, int min, int max) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                int number = Integer.parseInt(input);

                if (number >= min && number <= max) {

                    return number;
                }

                System.out.println(
                        "Please select a number from "
                                + min + " to " + max + ".");

            } catch (NumberFormatException e) {

                System.out.println(
                        "Please enter a valid number.");
            }
        }
    }

    // Read a line of text
    public String readText(String prompt) {

        System.out.print(prompt);

        return scanner.nextLine().trim();
    }
}
