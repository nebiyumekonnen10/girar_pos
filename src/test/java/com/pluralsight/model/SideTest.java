
package com.pluralsight.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SideTest {

    @Test
    void createSide() {

        Side side = new Side(SideType.SAMBUSA);

        assertEquals(SideType.SAMBUSA, side.getType());
        assertEquals("Sambusa", side.getName());
    }

    @Test
    void sideDescription() {

        Side side = new Side(SideType.EXTRA_INJERA);

        assertEquals(
                "Extra Injera",
                side.getDescription()
        );
    }

    @Test
    void rejectMissingSide() {

        assertThrows(IllegalArgumentException.class, () ->
                new Side(null)
        );
    }
}
