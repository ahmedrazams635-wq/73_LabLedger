import 'package:flutter/material.dart';
import '../models/test_type.dart';
import '../services/test_type_service.dart';

class TestCatalogScreen extends StatefulWidget {
  const TestCatalogScreen({super.key});

  @override
  State<TestCatalogScreen> createState() => _TestCatalogScreenState();
}

class _TestCatalogScreenState extends State<TestCatalogScreen> {
  final _service = TestTypeService();
  List<TestType> _types = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final types = await _service.list(activeOnly: false);
      setState(() => _types = types);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _openForm() async {
    final codeCtrl = TextEditingController();
    final nameCtrl = TextEditingController();
    final categoryCtrl = TextEditingController();
    final unitCtrl = TextEditingController();
    final lowCtrl = TextEditingController();
    final highCtrl = TextEditingController();
    final priceCtrl = TextEditingController();

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: const Text('New Test Type'),
        content: SizedBox(
          width: 420,
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            TextField(controller: codeCtrl, decoration: const InputDecoration(labelText: 'Code (e.g. CBC)')),
            TextField(controller: nameCtrl, decoration: const InputDecoration(labelText: 'Name')),
            TextField(controller: categoryCtrl, decoration: const InputDecoration(labelText: 'Category')),
            TextField(controller: unitCtrl, decoration: const InputDecoration(labelText: 'Unit')),
            Row(children: [
              Expanded(child: TextField(controller: lowCtrl, decoration: const InputDecoration(labelText: 'Ref. Low'), keyboardType: TextInputType.number)),
              const SizedBox(width: 8),
              Expanded(child: TextField(controller: highCtrl, decoration: const InputDecoration(labelText: 'Ref. High'), keyboardType: TextInputType.number)),
            ]),
            TextField(controller: priceCtrl, decoration: const InputDecoration(labelText: 'Price'), keyboardType: TextInputType.number),
          ]),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
        ],
      ),
    );

    if (result == true) {
      await _service.create(TestType(
        code: codeCtrl.text.trim(),
        name: nameCtrl.text.trim(),
        category: categoryCtrl.text.trim(),
        unit: unitCtrl.text.trim(),
        referenceRangeLow: double.tryParse(lowCtrl.text),
        referenceRangeHigh: double.tryParse(highCtrl.text),
        price: double.tryParse(priceCtrl.text),
      ));
      _load();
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
              const Text('Test Catalog', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              FilledButton.icon(onPressed: _openForm, icon: const Icon(Icons.add), label: const Text('New Test Type')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _types.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final t = _types[i];
                        return ListTile(
                          leading: CircleAvatar(child: Text(t.code.substring(0, t.code.length > 2 ? 2 : t.code.length))),
                          title: Text('${t.name} (${t.code})'),
                          subtitle: Text('${t.category ?? ''} · Range: ${t.referenceRangeLow ?? '-'} - ${t.referenceRangeHigh ?? '-'} ${t.unit ?? ''}'),
                          trailing: Text(t.price != null ? '\$${t.price}' : ''),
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
