
package com.pluralsight;

import com.pluralsight.model.PricingConfig;
import com.pluralsight.service.PricingService;
import com.pluralsight.ui.console.ConsoleApp;
import com.pluralsight.ui.console.ConsoleInput;
import com.pluralsight.ui.console.DrinkMenu;
import com.pluralsight.ui.console.IngredientMenu;
import com.pluralsight.ui.console.OrderReviewMenu;
import com.pluralsight.ui.console.PlatterMenu;
import com.pluralsight.ui.console.SideMenu;

import java.util.Scanner;

public class GirarPosApp {

    public static void main(String[] args) {

        PricingConfig pricing = PricingConfig.load();

        PricingService pricingService = new PricingService(pricing);

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleInput input = new ConsoleInput(scanner);

            IngredientMenu ingredientMenu = new IngredientMenu(
                    input, pricing);

            PlatterMenu platterMenu = new PlatterMenu(
                    input, pricing, pricingService, ingredientMenu);

            DrinkMenu drinkMenu = new DrinkMenu(
                    input, pricing);

            SideMenu sideMenu = new SideMenu(
                    input, pricing);

            OrderReviewMenu orderReviewMenu = new OrderReviewMenu(
                    input, pricingService, platterMenu,
                    drinkMenu, sideMenu);

            ConsoleApp app = new ConsoleApp(
                    input, pricingService, platterMenu,
                    drinkMenu, sideMenu, orderReviewMenu);

            app.run();
        }
    }
}
