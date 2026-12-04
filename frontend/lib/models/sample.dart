import 'patient.dart';

class Sample {
  final int? id;
  final String? sampleCode;
  final Patient? patient;
  final String? sampleType;
  final String status;
  final String? notes;

  Sample({
    this.id,
    this.sampleCode,
    this.patient,
    this.sampleType,
    required this.status,
    this.notes,
  });

  factory Sample.fromJson(Map<String, dynamic> json) => Sample(
        id: json['id'],
        sampleCode: json['sampleCode'],
        patient: json['patient'] != null ? Patient.fromJson(json['patient']) : null,
        sampleType: json['sampleType'],
        status: json['status'] ?? 'REGISTERED',
        notes: json['notes'],
      );
}
