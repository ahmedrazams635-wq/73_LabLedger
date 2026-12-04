package com.labledger.controller;

import com.labledger.dto.InventoryDtos.InventoryItemRequest;
import com.labledger.dto.InventoryDtos.StockTransactionRequest;
import com.labledger.entity.InventoryItem;
import com.labledger.security.UserPrincipal;
import com.labledger.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ResponseEntity<Page<InventoryItem>> list(@RequestParam(required = false) String q, Pageable pageable) {
        return ResponseEntity.ok(inventoryService.list(q, pageable));
    }

    @GetMapping("/low-stock")
    public ResponseEntity<List<InventoryItem>> lowStock() {
        return ResponseEntity.ok(inventoryService.lowStock());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<InventoryItem> create(@Valid @RequestBody InventoryItemRequest request) {
        return ResponseEntity.ok(inventoryService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER')")
    public ResponseEntity<InventoryItem> update(@PathVariable Long id, @Valid @RequestBody InventoryItemRequest request) {
        return ResponseEntity.ok(inventoryService.update(id, request));
    }

    @PostMapping("/{id}/stock-in")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER','LAB_TECHNICIAN')")
    public ResponseEntity<InventoryItem> stockIn(@PathVariable Long id, @Valid @RequestBody StockTransactionRequest request,
                                                  @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(inventoryService.stockIn(id, request.quantity(), request.reference(), principal.getUser()));
    }

    @PostMapping("/{id}/stock-out")
    @PreAuthorize("hasAnyRole('ADMINISTRATOR','LAB_MANAGER','LAB_TECHNICIAN')")
    public ResponseEntity<InventoryItem> stockOut(@PathVariable Long id, @Valid @RequestBody StockTransactionRequest request,
                                                   @AuthenticationPrincipal UserPrincipal principal) {
        return ResponseEntity.ok(inventoryService.stockOut(id, request.quantity(), request.reference(), principal.getUser()));
    }
}
