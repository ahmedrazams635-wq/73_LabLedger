import 'package:flutter/material.dart';
import '../models/sample.dart';
import '../models/test_request.dart';
import '../models/test_type.dart';
import '../services/sample_service.dart';
import '../services/test_request_service.dart';
import '../services/test_type_service.dart';
import '../widgets/status_chip.dart';

class TestRequestsScreen extends StatefulWidget {
  const TestRequestsScreen({super.key});

  @override
  State<TestRequestsScreen> createState() => _TestRequestsScreenState();
}

class _TestRequestsScreenState extends State<TestRequestsScreen> {
  final _service = TestRequestService();
  final _sampleService = SampleService();
  final _testTypeService = TestTypeService();
  List<TestRequestModel> _requests = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final requests = await _service.list();
      setState(() => _requests = requests);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _openCreateDialog() async {
    final samples = await _sampleService.list();
    final testTypes = await _testTypeService.list();
    if (!mounted || samples.isEmpty || testTypes.isEmpty) return;

    Sample? selectedSample = samples.first;
    TestType? selectedType = testTypes.first;
    String priority = 'ROUTINE';

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('New Test Request'),
          content: SizedBox(
            width: 420,
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              DropdownButtonFormField<Sample>(
                value: selectedSample,
                decoration: const InputDecoration(labelText: 'Sample'),
                items: samples.map((s) => DropdownMenuItem(value: s, child: Text('${s.sampleCode} — ${s.patient?.fullName ?? ''}'))).toList(),
                onChanged: (v) => setLocal(() => selectedSample = v),
              ),
              DropdownButtonFormField<TestType>(
                value: selectedType,
                decoration: const InputDecoration(labelText: 'Test type'),
                items: testTypes.map((t) => DropdownMenuItem(value: t, child: Text(t.name))).toList(),
                onChanged: (v) => setLocal(() => selectedType = v),
              ),
              DropdownButtonFormField<String>(
                value: priority,
                decoration: const InputDecoration(labelText: 'Priority'),
                items: const ['ROUTINE', 'URGENT', 'STAT'].map((p) => DropdownMenuItem(value: p, child: Text(p))).toList(),
                onChanged: (v) => setLocal(() => priority = v ?? 'ROUTINE'),
              ),
            ]),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Create')),
          ],
        ),
      ),
    );

    if (result == true && selectedSample != null && selectedType != null) {
      await _service.create(sampleId: selectedSample!.id!, testTypeId: selectedType!.id!, priority: priority);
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
              const Text('Test Requests', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              FilledButton.icon(onPressed: _openCreateDialog, icon: const Icon(Icons.add), label: const Text('New Request')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _requests.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final r = _requests[i];
                        return ListTile(
                          leading: const Icon(Icons.assignment_outlined),
                          title: Text('${r.testType?.name ?? ''}  —  ${r.sample?.sampleCode ?? ''}'),
                          subtitle: Text('Priority: ${r.priority}  ·  Technician: ${r.assignedTechnicianName ?? 'Unassigned'}'),
                          trailing: StatusChip(status: r.status),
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
