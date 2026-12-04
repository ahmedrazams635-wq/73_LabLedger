import 'package:flutter/material.dart';

class StatusChip extends StatelessWidget {
  final String status;
  const StatusChip({super.key, required this.status});

  Color _color() {
    switch (status) {
      case 'COMPLETED':
      case 'APPROVED':
      case 'NORMAL':
        return Colors.green;
      case 'PENDING':
      case 'REGISTERED':
      case 'PENDING_REVIEW':
        return Colors.orange;
      case 'PROCESSING':
      case 'IN_PROGRESS':
      case 'ASSIGNED':
        return Colors.blue;
      case 'REJECTED':
      case 'CANCELLED':
      case 'CRITICAL':
      case 'HIGH':
        return Colors.red;
      case 'LOW':
        return Colors.amber.shade800;
      default:
        return Colors.grey;
    }
  }

  @override
  Widget build(BuildContext context) {
    final color = _color();
    return Container(
      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
      decoration: BoxDecoration(color: color.withOpacity(0.12), borderRadius: BorderRadius.circular(16)),
      child: Text(status, style: TextStyle(color: color, fontWeight: FontWeight.bold, fontSize: 11)),
    );
  }
}
