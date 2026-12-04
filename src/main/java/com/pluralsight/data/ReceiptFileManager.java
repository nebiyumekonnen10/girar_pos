
package com.pluralsight.data;

import com.pluralsight.model.Receipt;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import java.nio.charset.StandardCharsets;
import java.nio.file.FileAlreadyExistsException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public class ReceiptFileManager {

    private final File receiptFolder;

    public ReceiptFileManager(String folderPath) {

        this.receiptFolder = new File(folderPath);
    }

    // Save the receipt to a text file
    public File save(Receipt receipt) throws IOException {

        createReceiptFolder();

        File receiptFile = new File(
                receiptFolder, receipt.getFilename());

        // Do not overwrite an existing receipt
        if (!receiptFile.createNewFile()) {

            throw new FileAlreadyExistsException(
                    receiptFile.getPath());
        }

        try (BufferedWriter writer = new BufferedWriter(
                new FileWriter(receiptFile, StandardCharsets.UTF_8))) {

            writer.write(receipt.getContent());

        } catch (IOException e) {

            if (!receiptFile.delete()) {

                throw new IOException(
                        "Could not remove incomplete receipt: "
                                + receiptFile.getPath(), e);
            }

            throw e;
        }

        return receiptFile;
    }

    private void createReceiptFolder() throws IOException {

        if (!receiptFolder.isDirectory()
                && !receiptFolder.mkdirs()
                && !receiptFolder.isDirectory()) {

            throw new IOException(
                    "Could not create receipts folder.");
        }
    }

    // Return saved receipts with the newest first
    public List<File> listReceipts() throws IOException {

        List<File> receipts = new ArrayList<>();

        if (!receiptFolder.exists()) {
            return receipts;
        }

        File[] files = receiptFolder.listFiles();

        if (files == null) {

            throw new IOException(
                    "Could not read receipts folder.");
        }

        Arrays.sort(files);

        for (int i = files.length - 1; i >= 0; i--) {

            File file = files[i];

            if (file.isFile()
                    && file.getName().matches(
                    "\\d{8}-\\d{6}\\.txt")) {

                receipts.add(file);
            }
        }

        return receipts;
    }

    // Read a saved receipt
    public String readReceipt(File receiptFile)
            throws IOException {

        StringBuilder content = new StringBuilder();

        try (BufferedReader reader = new BufferedReader(
                new FileReader(receiptFile, StandardCharsets.UTF_8))) {

            String line;

            while ((line = reader.readLine()) != null) {

                content.append(line).append("\n");
            }
        }

        return content.toString();
    }

    // Search by filename or receipt content
    public List<File> searchReceipts(String keyword)
            throws IOException {

        List<File> matches = new ArrayList<>();

        String search = keyword.toLowerCase(Locale.ROOT);

        for (File file : listReceipts()) {

            String filename =
                    file.getName().toLowerCase(Locale.ROOT);

            String content =
                    readReceipt(file).toLowerCase(Locale.ROOT);

            if (filename.contains(search)
                    || content.contains(search)) {

                matches.add(file);
            }
        }

        return matches;
    }
}
