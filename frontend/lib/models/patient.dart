class Patient {
  final int? id;
  final String? patientCode;
  final String firstName;
  final String lastName;
  final String? dateOfBirth;
  final String? gender;
  final String? phone;
  final String? email;
  final String? address;

  Patient({
    this.id,
    this.patientCode,
    required this.firstName,
    required this.lastName,
    this.dateOfBirth,
    this.gender,
    this.phone,
    this.email,
    this.address,
  });

  factory Patient.fromJson(Map<String, dynamic> json) => Patient(
        id: json['id'],
        patientCode: json['patientCode'],
        firstName: json['firstName'] ?? '',
        lastName: json['lastName'] ?? '',
        dateOfBirth: json['dateOfBirth'],
        gender: json['gender'],
        phone: json['phone'],
        email: json['email'],
        address: json['address'],
      );

  Map<String, dynamic> toJson() => {
        'firstName': firstName,
        'lastName': lastName,
        'dateOfBirth': dateOfBirth,
        'gender': gender,
        'phone': phone,
        'email': email,
        'address': address,
      };

  String get fullName => '$firstName $lastName';
}
