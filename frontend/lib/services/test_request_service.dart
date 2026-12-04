import '../models/test_request.dart';
import 'api_client.dart';

class TestRequestService {
  Future<List<TestRequestModel>> list({String? status}) async {
    final data = await ApiClient.get('/test-requests', query: {
      if (status != null) 'status': status,
      'size': '50',
    });
    final content = data['content'] as List;
    return content.map((e) => TestRequestModel.fromJson(e)).toList();
  }

  Future<TestRequestModel> create({required int sampleId, required int testTypeId, String priority = 'ROUTINE'}) async {
    final data = await ApiClient.post('/test-requests', {
      'sampleId': sampleId,
      'testTypeId': testTypeId,
      'priority': priority,
    });
    return TestRequestModel.fromJson(data);
  }

  Future<TestRequestModel> assign(int id, int technicianId) async {
    final data = await ApiClient.patch('/test-requests/$id/assign', {'technicianId': technicianId});
    return TestRequestModel.fromJson(data);
  }
}
