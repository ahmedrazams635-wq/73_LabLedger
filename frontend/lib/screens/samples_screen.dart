import 'package:flutter/material.dart';
import '../models/patient.dart';
import '../models/sample.dart';
import '../services/patient_service.dart';
import '../services/sample_service.dart';
import '../widgets/status_chip.dart';

class SamplesScreen extends StatefulWidget {
  const SamplesScreen({super.key});

  @override
  State<SamplesScreen> createState() => _SamplesScreenState();
}

class _SamplesScreenState extends State<SamplesScreen> {
  final _sampleService = SampleService();
  final _patientService = PatientService();
  List<Sample> _samples = [];
  bool _loading = true;
  String? _statusFilter;

  static const _statuses = ['REGISTERED', 'COLLECTED', 'RECEIVED', 'PROCESSING', 'COMPLETED', 'REJECTED'];
  static const _nextStatus = {
    'REGISTERED': 'COLLECTED',
    'COLLECTED': 'RECEIVED',
    'RECEIVED': 'PROCESSING',
    'PROCESSING': 'COMPLETED',
  };

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final samples = await _sampleService.list(status: _statusFilter);
      setState(() => _samples = samples);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _advance(Sample sample) async {
    final next = _nextStatus[sample.status];
    if (next == null) return;
    await _sampleService.updateStatus(sample.id!, next);
    _load();
  }

  Future<void> _openRegisterDialog() async {
    final patients = await _patientService.list();
    if (!mounted) return;
    Patient? selected = patients.isNotEmpty ? patients.first : null;
    final typeCtrl = TextEditingController(text: 'Whole Blood');
    final notesCtrl = TextEditingController();

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Register Sample'),
          content: SizedBox(
            width: 420,
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              DropdownButtonFormField<Patient>(
                value: selected,
                decoration: const InputDecoration(labelText: 'Patient'),
                items: patients.map((p) => DropdownMenuItem(value: p, child: Text(p.fullName))).toList(),
                onChanged: (v) => setLocal(() => selected = v),
              ),
              TextField(controller: typeCtrl, decoration: const InputDecoration(labelText: 'Sample type')),
              TextField(controller: notesCtrl, decoration: const InputDecoration(labelText: 'Notes')),
            ]),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: selected == null ? null : () => Navigator.pop(context, true), child: const Text('Register')),
          ],
        ),
      ),
    );

    if (result == true && selected != null) {
      await _sampleService.register(patientId: selected!.id!, sampleType: typeCtrl.text.trim(), notes: notesCtrl.text.trim());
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
              const Text('Samples', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              DropdownButton<String?>(
                value: _statusFilter,
                hint: const Text('All statuses'),
                items: [
                  const DropdownMenuItem(value: null, child: Text('All statuses')),
                  ..._statuses.map((s) => DropdownMenuItem(value: s, child: Text(s))),
                ],
                onChanged: (v) {
                  _statusFilter = v;
                  _load();
                },
              ),
              const SizedBox(width: 12),
              FilledButton.icon(onPressed: _openRegisterDialog, icon: const Icon(Icons.add), label: const Text('Register Sample')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _samples.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final s = _samples[i];
                        return ListTile(
                          leading: const Icon(Icons.science_outlined),
                          title: Text('${s.sampleCode}  —  ${s.patient?.fullName ?? ''}'),
                          subtitle: Text(s.sampleType ?? ''),
                          trailing: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              StatusChip(status: s.status),
                              if (_nextStatus.containsKey(s.status)) ...[
                                const SizedBox(width: 8),
                                TextButton(onPressed: () => _advance(s), child: Text('Mark ${_nextStatus[s.status]}')),
                              ],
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
