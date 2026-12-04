import '../models/patient.dart';
import 'api_client.dart';

class PatientService {
  Future<List<Patient>> list({String? query}) async {
    final data = await ApiClient.get('/patients', query: {
      if (query != null && query.isNotEmpty) 'q': query,
      'size': '50',
    });
    final content = data['content'] as List;
    return content.map((e) => Patient.fromJson(e)).toList();
  }

  Future<Patient> create(Patient patient) async {
    final data = await ApiClient.post('/patients', patient.toJson());
    return Patient.fromJson(data);
  }

  Future<Patient> update(int id, Patient patient) async {
    final data = await ApiClient.put('/patients/$id', patient.toJson());
    return Patient.fromJson(data);
  }
}
