package com.pluralsight;

import com.pluralsight.model.PricingConfig;
import com.pluralsight.service.PricingService;
import com.pluralsight.ui.console.ConsoleApp;
import com.pluralsight.ui.console.ConsoleInput;

import java.util.Scanner;

public class GirarPosApp {

    public static void main(String[] args) {

        PricingConfig pricing = PricingConfig.load();

        PricingService pricingService = new PricingService(pricing);

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleInput input = new ConsoleInput(scanner);

            ConsoleApp app = new ConsoleApp(
                    input, pricingService);

            app.run();
        }
    }
}