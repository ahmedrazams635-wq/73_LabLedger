import '../models/test_result.dart';
import 'api_client.dart';

class TestResultService {
  Future<List<TestResultModel>> list({String? status}) async {
    final data = await ApiClient.get('/test-results', query: {
      if (status != null) 'status': status,
      'size': '50',
    });
    final content = data['content'] as List;
    return content.map((e) => TestResultModel.fromJson(e)).toList();
  }

  Future<TestResultModel> record({required int testRequestId, required String resultValue, String? unit, String? comments}) async {
    final data = await ApiClient.post('/test-results', {
      'testRequestId': testRequestId,
      'resultValue': resultValue,
      'unit': unit,
      'comments': comments,
    });
    return TestResultModel.fromJson(data);
  }

  Future<TestResultModel> review(int id, bool approve, {String? comments}) async {
    final data = await ApiClient.patch('/test-results/$id/review', {
      'approve': approve,
      'comments': comments,
    });
    return TestResultModel.fromJson(data);
  }

  Future<List<int>> downloadReport(int id) => ApiClient.getBytes('/test-results/$id/report');
}
