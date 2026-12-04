import 'package:flutter/material.dart';
import '../models/patient.dart';
import '../services/patient_service.dart';

class PatientsScreen extends StatefulWidget {
  const PatientsScreen({super.key});

  @override
  State<PatientsScreen> createState() => _PatientsScreenState();
}

class _PatientsScreenState extends State<PatientsScreen> {
  final _service = PatientService();
  List<Patient> _patients = [];
  bool _loading = true;
  String _query = '';

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final patients = await _service.list(query: _query);
      setState(() => _patients = patients);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _openForm({Patient? existing}) async {
    final firstNameCtrl = TextEditingController(text: existing?.firstName);
    final lastNameCtrl = TextEditingController(text: existing?.lastName);
    final phoneCtrl = TextEditingController(text: existing?.phone);
    final emailCtrl = TextEditingController(text: existing?.email);
    final addressCtrl = TextEditingController(text: existing?.address);

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => AlertDialog(
        title: Text(existing == null ? 'Register Patient' : 'Edit Patient'),
        content: SizedBox(
          width: 420,
          child: Column(mainAxisSize: MainAxisSize.min, children: [
            TextField(controller: firstNameCtrl, decoration: const InputDecoration(labelText: 'First name')),
            TextField(controller: lastNameCtrl, decoration: const InputDecoration(labelText: 'Last name')),
            TextField(controller: phoneCtrl, decoration: const InputDecoration(labelText: 'Phone')),
            TextField(controller: emailCtrl, decoration: const InputDecoration(labelText: 'Email')),
            TextField(controller: addressCtrl, decoration: const InputDecoration(labelText: 'Address')),
          ]),
        ),
        actions: [
          TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
          FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
        ],
      ),
    );

    if (result == true) {
      final patient = Patient(
        firstName: firstNameCtrl.text.trim(),
        lastName: lastNameCtrl.text.trim(),
        phone: phoneCtrl.text.trim(),
        email: emailCtrl.text.trim(),
        address: addressCtrl.text.trim(),
      );
      if (existing == null) {
        await _service.create(patient);
      } else {
        await _service.update(existing.id!, patient);
      }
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
              const Text('Patients', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              SizedBox(
                width: 280,
                child: TextField(
                  decoration: const InputDecoration(labelText: 'Search', prefixIcon: Icon(Icons.search)),
                  onSubmitted: (v) {
                    _query = v;
                    _load();
                  },
                ),
              ),
              const SizedBox(width: 12),
              FilledButton.icon(onPressed: () => _openForm(), icon: const Icon(Icons.add), label: const Text('Register Patient')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _patients.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final p = _patients[i];
                        return ListTile(
                          leading: const CircleAvatar(child: Icon(Icons.person)),
                          title: Text(p.fullName),
                          subtitle: Text('${p.patientCode ?? ''}  ·  ${p.phone ?? '-'}  ·  ${p.email ?? '-'}'),
                          trailing: IconButton(icon: const Icon(Icons.edit), onPressed: () => _openForm(existing: p)),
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
