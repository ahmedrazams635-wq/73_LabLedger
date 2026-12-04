// ignore: avoid_web_libraries_in_flutter
import 'dart:html' as html;

import 'package:flutter/material.dart';
import '../models/test_request.dart';
import '../models/test_result.dart';
import '../services/test_request_service.dart';
import '../services/test_result_service.dart';
import '../widgets/status_chip.dart';

class ResultsScreen extends StatefulWidget {
  const ResultsScreen({super.key});

  @override
  State<ResultsScreen> createState() => _ResultsScreenState();
}

class _ResultsScreenState extends State<ResultsScreen> {
  final _resultService = TestResultService();
  final _requestService = TestRequestService();
  List<TestResultModel> _results = [];
  bool _loading = true;

  @override
  void initState() {
    super.initState();
    _load();
  }

  Future<void> _load() async {
    setState(() => _loading = true);
    try {
      final results = await _resultService.list();
      setState(() => _results = results);
    } finally {
      setState(() => _loading = false);
    }
  }

  Future<void> _openRecordDialog() async {
    final pending = await _requestService.list(status: 'ASSIGNED');
    final inProgress = await _requestService.list(status: 'IN_PROGRESS');
    final candidates = [...pending, ...inProgress];
    if (!mounted || candidates.isEmpty) return;

    TestRequestModel selected = candidates.first;
    final valueCtrl = TextEditingController();
    final commentsCtrl = TextEditingController();

    final result = await showDialog<bool>(
      context: context,
      builder: (context) => StatefulBuilder(
        builder: (context, setLocal) => AlertDialog(
          title: const Text('Record Result'),
          content: SizedBox(
            width: 420,
            child: Column(mainAxisSize: MainAxisSize.min, children: [
              DropdownButtonFormField<TestRequestModel>(
                value: selected,
                decoration: const InputDecoration(labelText: 'Test request'),
                items: candidates
                    .map((r) => DropdownMenuItem(value: r, child: Text('${r.testType?.name ?? ''} — ${r.sample?.sampleCode ?? ''}')))
                    .toList(),
                onChanged: (v) => setLocal(() => selected = v ?? selected),
              ),
              TextField(controller: valueCtrl, decoration: const InputDecoration(labelText: 'Result value')),
              TextField(controller: commentsCtrl, decoration: const InputDecoration(labelText: 'Comments')),
            ]),
          ),
          actions: [
            TextButton(onPressed: () => Navigator.pop(context, false), child: const Text('Cancel')),
            FilledButton(onPressed: () => Navigator.pop(context, true), child: const Text('Save')),
          ],
        ),
      ),
    );

    if (result == true) {
      await _resultService.record(testRequestId: selected.id!, resultValue: valueCtrl.text.trim(), comments: commentsCtrl.text.trim());
      _load();
    }
  }

  Future<void> _review(TestResultModel result, bool approve) async {
    await _resultService.review(result.id!, approve);
    _load();
  }

  Future<void> _downloadReport(TestResultModel result) async {
    final bytes = await _resultService.downloadReport(result.id!);
    final blob = html.Blob([bytes], 'application/pdf');
    final url = html.Url.createObjectUrlFromBlob(blob);
    html.AnchorElement(href: url)
      ..setAttribute('download', 'labledger-report-${result.id}.pdf')
      ..click();
    html.Url.revokeObjectUrl(url);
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
              const Text('Test Results', style: TextStyle(fontSize: 22, fontWeight: FontWeight.bold)),
              const Spacer(),
              FilledButton.icon(onPressed: _openRecordDialog, icon: const Icon(Icons.add), label: const Text('Record Result')),
            ],
          ),
          const SizedBox(height: 16),
          Expanded(
            child: _loading
                ? const Center(child: CircularProgressIndicator())
                : Card(
                    child: ListView.separated(
                      itemCount: _results.length,
                      separatorBuilder: (_, __) => const Divider(height: 1),
                      itemBuilder: (context, i) {
                        final r = _results[i];
                        return ListTile(
                          leading: const Icon(Icons.fact_check_outlined),
                          title: Text('${r.testRequest?.testType?.name ?? ''}  —  ${r.resultValue ?? ''} ${r.unit ?? ''}'),
                          subtitle: Text('Ref: ${r.referenceRange ?? '-'}   Flag: ${r.flag ?? '-'}'),
                          trailing: Row(
                            mainAxisSize: MainAxisSize.min,
                            children: [
                              StatusChip(status: r.status),
                              if (r.status == 'PENDING_REVIEW') ...[
                                IconButton(icon: const Icon(Icons.check, color: Colors.green), onPressed: () => _review(r, true)),
                                IconButton(icon: const Icon(Icons.close, color: Colors.red), onPressed: () => _review(r, false)),
                              ],
                              if (r.status == 'APPROVED')
                                IconButton(icon: const Icon(Icons.picture_as_pdf), onPressed: () => _downloadReport(r)),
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
