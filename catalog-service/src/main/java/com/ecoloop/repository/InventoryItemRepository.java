package com.ecoloop.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ecoloop.model.inventory.InventoryItem;

import java.util.Optional;
import java.util.UUID;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, UUID> {

    Optional<InventoryItem> findByProductId(UUID productId);
}