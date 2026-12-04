import 'package:flutter/foundation.dart';
import '../models/user.dart';
import 'api_client.dart';

class AuthService extends ChangeNotifier {
  AppUser? currentUser;

  Future<void> init() async {
    await ApiClient.loadToken();
  }

  bool get isLoggedIn => ApiClient.isAuthenticated;

  Future<void> login(String username, String password) async {
    final data = await ApiClient.post('/auth/login', {
      'username': username,
      'password': password,
    });
    await ApiClient.setToken(data['token']);
    currentUser = AppUser.fromJson(data);
    notifyListeners();
  }

  Future<void> logout() async {
    await ApiClient.setToken(null);
    currentUser = null;
    notifyListeners();
  }

  bool hasRole(List<String> roles) {
    return currentUser != null && roles.contains(currentUser!.role);
  }
}
