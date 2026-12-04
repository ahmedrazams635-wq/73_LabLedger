import 'package:flutter/material.dart';
import '../models/inventory_item.dart';
import '../services/inventory_service.dart';

class InventoryScreen extends StatefulWidget {
  const InventoryScreen({super.key});

  @override
  State<InventoryScreen> createState() => _InventoryScreenState();
}

class _InventoryScreenState extends State<InventoryScreen> {
  final _service = InventoryService();
  List<InventoryItemModel> _items = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final items = await _service.list();
      setState(() => _items = items);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _openCreateDialog() async {
    final nameCtrl = TextEditingController();
    final categoryCtrl = TextEditingController();
    final uomCtrl = TextEditingController();
    final qtyCtrl = TextEditingController(text: '0');
    final reorderCtrl = TextEditingController(text: '0');
    final supplierCtrl = TextEditingController();

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('New Inventory Item'),
        content: SizedBox(
          width: 420,
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            TextField(controller: nameCtrl, decoration: const InputDecoration(labelText: 'Name')),
            TextField(controller: categoryCtrl, decoration: const InputDecoration(labelText: 'Category')),
            TextField(controller: uomCtrl, decoration: const InputDecoration(labelText: 'Unit of measure')),
            Row(children: [
              Expanded(child: TextField(controller: qtyCtrl, decoration: const InputDecoration(labelText: 'Quantity on hand'), keyboardType: TextInputType.number)),
              const SizedBox(width: 8),
              Expanded(child: TextField(controller: reorderCtrl, decoration: const InputDecoration(labelText: 'Reorder level'), keyboardType: TextInputType.number)),
            ]),
            TextField(controller: supplierCtrl, decoration: const InputDecoration(labelText: 'Supplier')),
          ]),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
        ],
      ),
    );

    if (result == true) {
      await _service.create(InventoryItemModel(
        name: nameCtrl.text.trim(),
        category: categoryCtrl.text.trim(),
        unitOfMeasure: uomCtrl.text.trim(),
        quantityOnHand: int.tryParse(qtyCtrl.text) ?? 0,
        reorderLevel: int.tryParse(reorderCtrl.text) ?? 0,
        supplier: supplierCtrl.text.trim(),
      ));
      _load();
    }
  }

  Future<void> _adjustStock(InventoryItemModel item, bool stockIn) async {
    final qtyCtrl = TextEditingController(text: '1');
    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(stockIn ? 'Stock In — ${item.name}' : 'Stock Out — ${item.name}'),
        content: TextField(
          controller: qtyCtrl,
          decoration: const InputDecoration(labelText: 'Quantity'),
          keyboardType: TextInputType.number,
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Confirm')),
        ],
      ),
    );
    if (result == true) {
      final qty = int.tryParse(qtyCtrl.text) ?? 0;
      if (qty > 0) {
        if (stockIn) {
          await _service.stockIn(item.id!, qty);
        } else {
          await _service.stockOut(item.id!, qty);
        }
        _load();
      }
    }
  }

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.stretch,
        children: [
          Row(
            children: [
              const Text('Inventory & Reagents', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              FilledButton.icon(onPressed: _openCreateDialog, icon: const Icon(Icons.add), label: const Text('New Item')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _items.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final item = _items[i];
                        return ListTile(
                          leading: Icon(Icons.inventory_2, color: item.isLowStock ? Colors.red : null),
                          title: Text(item.name),
                          subtitle: Text('${item.category ?? ''} · On hand: ${item.quantityOnHand} ${item.unitOfMeasure ?? ''} · Reorder at: ${item.reorderLevel}'),
                          trailing: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              if (item.isLowStock) const Icon(Icons.warning_amber, color: Colors.red),
                              IconButton(icon: const Icon(Icons.add_circle_outline), tooltip: 'Stock in', onPressed: () => _adjustStock(item, true)),
                              IconButton(icon: const Icon(Icons.remove_circle_outline), tooltip: 'Stock out', onPressed: () => _adjustStock(item, false)),
                            ],
                          ),
                        );
                      },
                    ),
                  ),
          ),
        ],
      ),
    );
  }
}
