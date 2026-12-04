import 'test_request.dart';

class TestResultModel {
  final int? id;
  final TestRequestModel? testRequest;
  final String? resultValue;
  final String? unit;
  final String? referenceRange;
  final String? flag;
  final String status;
  final String? comments;

  TestResultModel({
    this.id,
    this.testRequest,
    this.resultValue,
    this.unit,
    this.referenceRange,
    this.flag,
    required this.status,
    this.comments,
  });

  factory TestResultModel.fromJson(Map<String, dynamic> json) => TestResultModel(
        id: json['id'],
        testRequest: json['testRequest'] != null ? TestRequestModel.fromJson(json['testRequest']) : null,
        resultValue: json['resultValue'],
        unit: json['unit'],
        referenceRange: json['referenceRange'],
        flag: json['flag'],
        status: json['status'] ?? 'PENDING_REVIEW',
        comments: json['comments'],
      );
}
