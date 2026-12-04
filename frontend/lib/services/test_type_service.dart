import '../models/test_type.dart';
import 'api_client.dart';

class TestTypeService {
  Future<List<TestType>> list({bool activeOnly = true}) async {
    final data = await ApiClient.get('/test-types', query: {
      'activeOnly': activeOnly.toString(),
      'size': '100',
    });
    final content = data['content'] as List;
    return content.map((e) => TestType.fromJson(e)).toList();
  }

  Future<TestType> create(TestType type) async {
    final data = await ApiClient.post('/test-types', type.toJson());
    return TestType.fromJson(data);
  }
}
