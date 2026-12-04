
package com.pluralsight.ui.console;

import com.pluralsight.data.ReceiptFileManager;

import java.awt.Desktop;

import java.io.File;
import java.io.IOException;

import java.util.List;

public class ReceiptHistoryMenu {

    private final ConsoleInput input;
    private final ReceiptFileManager receiptFileManager;

    public ReceiptHistoryMenu(
            ConsoleInput input,
            ReceiptFileManager receiptFileManager) {

        this.input = input;
        this.receiptFileManager = receiptFileManager;
    }

    // Display the receipt history menu
    public void show() {

        while (true) {

            System.out.println();
            System.out.println("================================");
            System.out.println("        RECEIPT HISTORY");
            System.out.println("================================");

            System.out.println("1. View All Receipts");
            System.out.println("2. Search Receipts");
            System.out.println("0. Back to Home");

            int choice = input.readInt(
                    "\nSelect an option: ", 0, 2);

            try {

                switch (choice) {

                    case 1:
                        viewReceipts(
                                receiptFileManager.listReceipts());
                        break;

                    case 2:
                        searchReceipts();
                        break;

                    case 0:
                        return;
                }

            } catch (IOException e) {

                System.out.println(
                        "\nCould not open receipts.");

                System.out.println(
                        "Error: " + e.getMessage());
            }
        }
    }

    private void searchReceipts() throws IOException {

        String keyword = input.readText(
                "\nEnter a date, item name or keyword (0 to cancel): ");

        if (keyword.equals("0") || keyword.isEmpty()) {
            return;
        }

        List<File> results =
                receiptFileManager.searchReceipts(keyword);

        viewReceipts(results);
    }

    // Display the available receipts
    private void viewReceipts(List<File> receipts)
            throws IOException {

        if (receipts.isEmpty()) {

            System.out.println("\nNo receipts found.");
            return;
        }

        System.out.println("\n--- SAVED RECEIPTS ---");

        for (int i = 0; i < receipts.size(); i++) {

            System.out.println((i + 1) + ". "
                    + receipts.get(i).getName());
        }

        System.out.println("0. Back");

        int choice = input.readInt(
                "\nSelect a receipt: ", 0, receipts.size());

        if (choice == 0) {
            return;
        }

        File receiptFile = receipts.get(choice - 1);

        openReceipt(receiptFile);
    }

    // Display the original receipt
    private void openReceipt(File receiptFile)
            throws IOException {

        System.out.println("\n--- SAVED RECEIPT ---");

        System.out.println(
                "Filename: " + receiptFile.getName());

        System.out.println();

        System.out.println(
                receiptFileManager.readReceipt(receiptFile));

        System.out.println("1. Print Receipt");
        System.out.println("0. Back to History");

        int choice = input.readInt(
                "\nSelect an option: ", 0, 1);

        if (choice == 1) {

            printReceipt(receiptFile);
        }
    }

    // Send the original receipt to the printing application
    private void printReceipt(File receiptFile) {

        try {

            if (!Desktop.isDesktopSupported()) {

                displayPrintLocation(receiptFile);
                return;
            }

            Desktop desktop = Desktop.getDesktop();

            if (!desktop.isSupported(Desktop.Action.PRINT)) {

                displayPrintLocation(receiptFile);
                return;
            }

            desktop.print(receiptFile);

            System.out.println(
                    "\nReceipt sent to the printing application.");

        } catch (IOException | UnsupportedOperationException
                 | SecurityException e) {

            System.out.println(
                    "\nCould not print the receipt.");

            displayPrintLocation(receiptFile);
        }
    }

    private void displayPrintLocation(File receiptFile) {

        System.out.println(
                "\nOpen and print the receipt manually:");

        System.out.println(receiptFile.getAbsolutePath());
    }
}
