import '../models/sample.dart';
import 'api_client.dart';

class SampleService {
  Future<List<Sample>> list({String? query, String? status}) async {
    final data = await ApiClient.get('/samples', query: {
      if (query != null && query.isNotEmpty) 'q': query,
      if (status != null) 'status': status,
      'size': '50',
    });
    final content = data['content'] as List;
    return content.map((e) => Sample.fromJson(e)).toList();
  }

  Future<Sample> register({required int patientId, String? sampleType, String? notes}) async {
    final data = await ApiClient.post('/samples', {
      'patientId': patientId,
      'sampleType': sampleType,
      'notes': notes,
    });
    return Sample.fromJson(data);
  }

  Future<Sample> updateStatus(int id, String status) async {
    final data = await ApiClient.patch('/samples/$id/status', {'status': status});
    return Sample.fromJson(data);
  }
}
