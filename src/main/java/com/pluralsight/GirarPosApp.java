
package com.pluralsight;

import com.pluralsight.data.ReceiptFileManager;

import com.pluralsight.model.PricingConfig;

import com.pluralsight.service.OrderService;
import com.pluralsight.service.PricingService;
import com.pluralsight.service.ReceiptFormatter;

import com.pluralsight.ui.console.ConsoleApp;
import com.pluralsight.ui.console.ConsoleInput;
import com.pluralsight.ui.console.DrinkMenu;
import com.pluralsight.ui.console.IngredientMenu;
import com.pluralsight.ui.console.OrderReviewMenu;
import com.pluralsight.ui.console.PlatterMenu;
import com.pluralsight.ui.console.ReceiptHistoryMenu;
import com.pluralsight.ui.console.SideMenu;
import com.pluralsight.ui.console.SignatureCustomizationMenu;

import java.util.Scanner;

public class GirarPosApp {

    public static void main(String[] args) {

        PricingConfig pricing = PricingConfig.load();

        PricingService pricingService =
                new PricingService(pricing);

        ReceiptFormatter receiptFormatter =
                new ReceiptFormatter(pricingService);

        ReceiptFileManager receiptFileManager =
                new ReceiptFileManager("receipts");

        OrderService orderService = new OrderService(
                receiptFormatter, receiptFileManager);

        try (Scanner scanner = new Scanner(System.in)) {

            ConsoleInput input = new ConsoleInput(scanner);

            IngredientMenu ingredientMenu =
                    new IngredientMenu(input, pricing);

            SignatureCustomizationMenu customizationMenu =
                    new SignatureCustomizationMenu(input, pricing);

            PlatterMenu platterMenu = new PlatterMenu(
                    input, pricing, pricingService,
                    ingredientMenu, customizationMenu);

            DrinkMenu drinkMenu =
                    new DrinkMenu(input, pricing);

            SideMenu sideMenu =
                    new SideMenu(input, pricing);

            OrderReviewMenu orderReviewMenu =
                    new OrderReviewMenu(
                            input, pricingService, platterMenu,
                            drinkMenu, sideMenu);

            ReceiptHistoryMenu receiptHistoryMenu =
                    new ReceiptHistoryMenu(
                            input, receiptFileManager);

            ConsoleApp app = new ConsoleApp(
                    input, pricingService, platterMenu,
                    drinkMenu, sideMenu, orderReviewMenu,
                    orderService, receiptHistoryMenu);

            app.run();
        }
    }
}
