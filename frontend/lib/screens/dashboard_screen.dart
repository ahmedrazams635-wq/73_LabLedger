import 'package:flutter/material.dart';
import '../services/dashboard_service.dart';
import '../widgets/stat_card.dart';

class DashboardScreen extends StatefulWidget {
  const DashboardScreen({super.key});

  @override
  State<DashboardScreen> createState() => _DashboardScreenState();
}

class _DashboardScreenState extends State<DashboardScreen> {
  final _service = DashboardService();
  Map<String, dynamic>? _stats;
  String? _error;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    try {
      final stats = await _service.getStats();
      setState(() => _stats = stats);
    } catch (e) {
      setState(() => _error = e.toString());
    }
  }

  @override
  Widget build(BuildContext context) {
    if (_error != null) return Center(child: Text('Failed to load dashboard: $_error'));
    if (_stats == null) return const Center(child: CircularProgressIndicator());

    final samplesByStatus = Map<String, dynamic>.from(_stats!['samplesByStatus'] ?? {});
    final testsByStatus = Map<String, dynamic>.from(_stats!['testRequestsByStatus'] ?? {});
    final pendingReviews = _stats!['pendingResultReviews'] ?? 0;
    final approved = _stats!['approvedResults'] ?? 0;
    final lowStockCount = _stats!['lowStockItemCount'] ?? 0;

    return RefreshIndicator(
      onRefresh: _load,
      child: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          const Text('Overview', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
          const SizedBox(height: 16),
          Wrap(
            spacing: 16,
            runSpacing: 16,
            children: [
              StatCard(title: 'Samples Received', value: '${samplesByStatus['RECEIVED'] ?? 0}', icon: Icons.move_to_inbox, color: Colors.blue),
              StatCard(title: 'Samples Processing', value: '${samplesByStatus['PROCESSING'] ?? 0}', icon: Icons.hourglass_top, color: Colors.orange),
              StatCard(title: 'Pending Test Requests', value: '${testsByStatus['PENDING'] ?? 0}', icon: Icons.pending_actions, color: Colors.deepPurple),
              StatCard(title: 'Tests Completed', value: '${testsByStatus['COMPLETED'] ?? 0}', icon: Icons.check_circle, color: Colors.green),
              StatCard(title: 'Pending Result Review', value: '$pendingReviews', icon: Icons.rate_review, color: Colors.redAccent),
              StatCard(title: 'Approved Results', value: '$approved', icon: Icons.verified, color: Colors.teal),
              StatCard(title: 'Low Stock Items', value: '$lowStockCount', icon: Icons.warning_amber, color: Colors.amber.shade800),
            ],
          ),
          const SizedBox(height: 32),
          const Text('Samples by Status', style: TextStyle(fontSize: 18, fontWeight: FontWeight.bold)),
          const SizedBox(height: 8),
          Card(
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                children: samplesByStatus.entries
                    .map((e) => _StatusRow(label: e.key, value: e.value))
                    .toList(),
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _StatusRow extends StatelessWidget {
  final String label;
  final dynamic value;
  const _StatusRow({required this.label, required this.value});

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        children: [
          Expanded(child: Text(label)),
          Text('$value', style: const TextStyle(fontWeight: FontWeight.bold)),
        ],
      ),
    );
  }
}
