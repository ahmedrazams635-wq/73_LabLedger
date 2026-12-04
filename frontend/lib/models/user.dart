class AppUser {
  final String username;
  final String fullName;
  final String role;

  AppUser({required this.username, required this.fullName, required this.role});

  factory AppUser.fromJson(Map<String, dynamic> json) => AppUser(
        username: json['username'] as String,
        fullName: json['fullName'] as String,
        role: json['role'] as String,
      );
}
