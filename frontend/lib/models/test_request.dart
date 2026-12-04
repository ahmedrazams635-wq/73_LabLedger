import 'sample.dart';
import 'test_type.dart';

class TestRequestModel {
  final int? id;
  final Sample? sample;
  final TestType? testType;
  final String status;
  final String priority;
  final String? assignedTechnicianName;

  TestRequestModel({
    this.id,
    this.sample,
    this.testType,
    required this.status,
    required this.priority,
    this.assignedTechnicianName,
  });

  factory TestRequestModel.fromJson(Map<String, dynamic> json) => TestRequestModel(
        id: json['id'],
        sample: json['sample'] != null ? Sample.fromJson(json['sample']) : null,
        testType: json['testType'] != null ? TestType.fromJson(json['testType']) : null,
        status: json['status'] ?? 'PENDING',
        priority: json['priority'] ?? 'ROUTINE',
        assignedTechnicianName: json['assignedTechnician'] != null ? json['assignedTechnician']['fullName'] : null,
      );
}
