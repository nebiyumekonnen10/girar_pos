package com.pluralsight;

import com.pluralsight.ui.console.ConsoleApp;
import com.pluralsight.ui.console.ConsoleInput;

import java.util.Scanner;

public class GirarPosApp {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleInput input = new ConsoleInput(scanner);

            ConsoleApp app = new ConsoleApp(input);

            app.run();
        }
    }
}