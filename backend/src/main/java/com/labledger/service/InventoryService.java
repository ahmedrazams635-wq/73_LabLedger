package com.labledger.service;

import com.labledger.dto.InventoryDtos.InventoryItemRequest;
import com.labledger.entity.InventoryItem;
import com.labledger.entity.InventoryTransaction;
import com.labledger.entity.User;
import com.labledger.entity.enums.TransactionType;
import com.labledger.exception.BadRequestException;
import com.labledger.exception.ResourceNotFoundException;
import com.labledger.repository.InventoryItemRepository;
import com.labledger.repository.InventoryTransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InventoryService {

    private final InventoryItemRepository itemRepository;
    private final InventoryTransactionRepository transactionRepository;

    public InventoryService(InventoryItemRepository itemRepository, InventoryTransactionRepository transactionRepository) {
        this.itemRepository = itemRepository;
        this.transactionRepository = transactionRepository;
    }

    public Page<InventoryItem> list(String query, Pageable pageable) {
        return (query == null || query.isBlank()) ? itemRepository.findAll(pageable) : itemRepository.search(query, pageable);
    }

    public InventoryItem get(Long id) {
        return itemRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Inventory item not found: " + id));
    }

    public InventoryItem create(InventoryItemRequest request) {
        InventoryItem item = new InventoryItem();
        apply(item, request);
        return itemRepository.save(item);
    }

    public InventoryItem update(Long id, InventoryItemRequest request) {
        InventoryItem item = get(id);
        apply(item, request);
        return itemRepository.save(item);
    }

    public InventoryItem stockIn(Long id, int quantity, String reference, User actor) {
        if (quantity <= 0) throw new BadRequestException("Quantity must be positive");
        InventoryItem item = get(id);
        item.setQuantityOnHand(item.getQuantityOnHand() + quantity);
        itemRepository.save(item);
        recordTransaction(item, TransactionType.STOCK_IN, quantity, reference, actor);
        return item;
    }

    public InventoryItem stockOut(Long id, int quantity, String reference, User actor) {
        if (quantity <= 0) throw new BadRequestException("Quantity must be positive");
        InventoryItem item = get(id);
        if (item.getQuantityOnHand() < quantity) throw new BadRequestException("Insufficient stock on hand");
        item.setQuantityOnHand(item.getQuantityOnHand() - quantity);
        itemRepository.save(item);
        recordTransaction(item, TransactionType.STOCK_OUT, quantity, reference, actor);
        return item;
    }

    public List<InventoryItem> lowStock() {
        return itemRepository.findLowStock();
    }

    private void recordTransaction(InventoryItem item, TransactionType type, int quantity, String reference, User actor) {
        InventoryTransaction tx = new InventoryTransaction();
        tx.setItem(item);
        tx.setType(type);
        tx.setQuantity(quantity);
        tx.setReference(reference);
        tx.setPerformedBy(actor);
        transactionRepository.save(tx);
    }

    private void apply(InventoryItem item, InventoryItemRequest request) {
        item.setName(request.name());
        item.setCategory(request.category());
        item.setUnitOfMeasure(request.unitOfMeasure());
        item.setQuantityOnHand(request.quantityOnHand());
        item.setReorderLevel(request.reorderLevel());
        item.setSupplier(request.supplier());
        item.setExpiryDate(request.expiryDate());
    }
}
