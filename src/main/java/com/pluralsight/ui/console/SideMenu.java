package com.pluralsight.ui.console;

import com.pluralsight.model.PricingConfig;
import com.pluralsight.model.Side;
import com.pluralsight.model.SideType;

public class SideMenu {

    private final ConsoleInput input;
    private final PricingConfig pricing;

    public SideMenu(ConsoleInput input, PricingConfig pricing) {

        this.input = input;
        this.pricing = pricing;
    }

    // Let the customer select an additional side
    public Side buildSide() {

        SideType[] types = SideType.values();

        System.out.println("\n--- SELECT SIDE ---");

        for (int i = 0; i < types.length; i++) {

            System.out.println((i + 1) + ". "
                    + types[i].getDisplayName()
                    + " - $" + pricing.getSidePrice(types[i]));
        }

        System.out.println("0. Cancel Side");

        int choice = input.readInt(
                "Select a side: ", 0, types.length);

        if (choice == 0) {
            return null;
        }

        return new Side(types[choice - 1]);
    }
}