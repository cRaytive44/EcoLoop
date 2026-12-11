
package com.ecoloop.model.inventory;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InventoryItemTest {

    private InventoryItem createInventory() {
        return new InventoryItem(
                UUID.randomUUID(),
                UUID.randomUUID(),
                new BigDecimal("100.000")
        );
    }

    @Test
    void shouldCalculateAvailableStock() {
        InventoryItem inventory = createInventory();

        inventory.reserveStock(new BigDecimal("15.000"));

        assertEquals(new BigDecimal("85.000"), inventory.getAvailableQuantity());
    }

    @Test
    void shouldRejectReservationWhenStockIsInsufficient() {
        InventoryItem inventory = createInventory();

        assertThrows(IllegalStateException.class, () ->
            inventory.reserveStock(new BigDecimal("101.000"))
        );
    }

    @Test
    void shouldReleaseReservedStock() {
        InventoryItem inventory = createInventory();

        inventory.reserveStock(new BigDecimal("15.000"));
        inventory.releaseStock(new BigDecimal("5.000"));

        assertEquals(new BigDecimal("10.000"), inventory.getReservedQuantity()
        );
    }

    @Test
    void shouldReducePhysicalStockWhenDispatched() {
        InventoryItem inventory = createInventory();

        inventory.reserveStock(new BigDecimal("15.000"));
        inventory.confirmDispatch(new BigDecimal("15.000"));

        assertEquals(new BigDecimal("85.000"), inventory.getOnHandQuantity());
        assertEquals(new BigDecimal("0.000"), inventory.getReservedQuantity());
    }
}
