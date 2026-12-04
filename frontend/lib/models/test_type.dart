class TestType {
  final int? id;
  final String code;
  final String name;
  final String? category;
  final String? unit;
  final double? referenceRangeLow;
  final double? referenceRangeHigh;
  final String? referenceRangeText;
  final num? price;
  final bool active;

  TestType({
    this.id,
    required this.code,
    required this.name,
    this.category,
    this.unit,
    this.referenceRangeLow,
    this.referenceRangeHigh,
    this.referenceRangeText,
    this.price,
    this.active = true,
  });

  factory TestType.fromJson(Map<String, dynamic> json) => TestType(
        id: json['id'],
        code: json['code'] ?? '',
        name: json['name'] ?? '',
        category: json['category'],
        unit: json['unit'],
        referenceRangeLow: (json['referenceRangeLow'] as num?)?.toDouble(),
        referenceRangeHigh: (json['referenceRangeHigh'] as num?)?.toDouble(),
        referenceRangeText: json['referenceRangeText'],
        price: json['price'],
        active: json['active'] ?? true,
      );

  Map<String, dynamic> toJson() => {
        'code': code,
        'name': name,
        'category': category,
        'unit': unit,
        'referenceRangeLow': referenceRangeLow,
        'referenceRangeHigh': referenceRangeHigh,
        'referenceRangeText': referenceRangeText,
        'price': price,
      };
}
