
package com.pluralsight.data;

import com.pluralsight.model.Receipt;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptFileManagerTest {

    @TempDir
    Path tempDir;

    private ReceiptFileManager createManager() {

        return new ReceiptFileManager(
                tempDir.resolve("receipts").toString());
    }

    private Receipt createReceipt(int second, String content) {

        LocalDateTime date = LocalDateTime.of(
                2026, 12, 3, 10, 30, second);

        return new Receipt(
                date,
                new BigDecimal("4.00"),
                content
        );
    }

    @Test
    void saveAndReadReceipt() throws IOException {

        ReceiptFileManager manager = createManager();

        Receipt receipt = createReceipt(
                0, "Medium Sprite\nOrder Total: $4.00\n");

        File savedFile = manager.save(receipt);

        assertTrue(savedFile.isFile());

        assertEquals("20261203-103000.txt",
                savedFile.getName());

        assertEquals(receipt.getContent(),
                manager.readReceipt(savedFile));
    }

    @Test
    void listReceiptsNewestFirst() throws IOException {

        ReceiptFileManager manager = createManager();

        File first = manager.save(
                createReceipt(0, "First receipt\n"));

        File second = manager.save(
                createReceipt(1, "Second receipt\n"));

        // Unrelated files should not appear in receipt history
        Files.writeString(
                tempDir.resolve("receipts").resolve("notes.txt"),
                "Not a receipt");

        List<File> receipts = manager.listReceipts();

        assertEquals(2, receipts.size());
        assertEquals(second, receipts.get(0));
        assertEquals(first, receipts.get(1));
    }

    @Test
    void searchReceiptsByDateAndContent() throws IOException {

        ReceiptFileManager manager = createManager();

        File spriteReceipt = manager.save(
                createReceipt(0, "Medium Sprite\n"));

        manager.save(createReceipt(1, "Sambusa\n"));

        assertEquals(List.of(spriteReceipt),
                manager.searchReceipts("sprite"));

        assertEquals(List.of(spriteReceipt),
                manager.searchReceipts("SPRITE"));

        assertEquals(2,
                manager.searchReceipts("20261203").size());

        assertTrue(
                manager.searchReceipts("unknown").isEmpty());
    }

    @Test
    void existingReceiptCannotBeOverwritten() throws IOException {

        ReceiptFileManager manager = createManager();

        Receipt original = createReceipt(
                0, "Original receipt\n");

        File savedFile = manager.save(original);

        Receipt duplicate = createReceipt(
                0, "Different receipt\n");

        assertThrows(FileAlreadyExistsException.class, () ->
                manager.save(duplicate));

        assertEquals("Original receipt\n",
                manager.readReceipt(savedFile));

        assertEquals(1, manager.listReceipts().size());
    }

    @Test
    void missingReceiptFolderReturnsEmptyList()
            throws IOException {

        ReceiptFileManager manager = createManager();

        assertTrue(manager.listReceipts().isEmpty());

        assertTrue(manager.searchReceipts("Sprite").isEmpty());
    }

    @Test
    void rejectInvalidReceiptFolder() throws IOException {

        Path blockedFolder = tempDir.resolve("receipts");

        Files.writeString(blockedFolder, "This is a file");

        ReceiptFileManager manager = createManager();

        Receipt receipt = createReceipt(
                0, "Test receipt\n");

        assertThrows(IOException.class, () ->
                manager.save(receipt));

        assertEquals("This is a file",
                Files.readString(blockedFolder));
    }
}
