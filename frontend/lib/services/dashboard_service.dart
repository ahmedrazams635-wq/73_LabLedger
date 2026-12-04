import 'api_client.dart';

class DashboardService {
  Future<Map<String, dynamic>> getStats() async {
    final data = await ApiClient.get('/dashboard/stats');
    return Map<String, dynamic>.from(data);
  }
}
