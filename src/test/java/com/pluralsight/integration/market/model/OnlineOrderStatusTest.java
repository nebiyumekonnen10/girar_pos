package com.pluralsight.integration.market.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class OnlineOrderStatusTest {

    @Test
    void newAdvancesToAccepted() {
        assertEquals(
                OnlineOrderStatus.ACCEPTED,
                OnlineOrderStatus.NEW.nextStatus().orElseThrow()
        );
    }

    @Test
    void acceptedAdvancesToPreparing() {
        assertEquals(
                OnlineOrderStatus.PREPARING,
                OnlineOrderStatus.ACCEPTED.nextStatus().orElseThrow()
        );
    }

    @Test
    void preparingAdvancesToReady() {
        assertEquals(
                OnlineOrderStatus.READY,
                OnlineOrderStatus.PREPARING.nextStatus().orElseThrow()
        );
    }

    @Test
    void readyAdvancesToCompleted() {
        assertEquals(
                OnlineOrderStatus.COMPLETED,
                OnlineOrderStatus.READY.nextStatus().orElseThrow()
        );
    }

    @Test
    void completedHasNoNextStatus() {

        assertTrue(
                OnlineOrderStatus.COMPLETED.nextStatus().isEmpty()
        );

        assertTrue(
                OnlineOrderStatus.COMPLETED.isCompleted()
        );

        assertFalse(
                OnlineOrderStatus.NEW.isCompleted()
        );
    }
}
