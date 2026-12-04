package com.labledger.repository;

import com.labledger.entity.InventoryItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface InventoryItemRepository extends JpaRepository<InventoryItem, Long> {

    @Query("select i from InventoryItem i where lower(i.name) like lower(concat('%', :q, '%'))")
    Page<InventoryItem> search(@org.springframework.data.repository.query.Param("q") String query, Pageable pageable);

    @Query("select i from InventoryItem i where i.quantityOnHand <= i.reorderLevel")
    List<InventoryItem> findLowStock();
}
