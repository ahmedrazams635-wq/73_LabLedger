class InventoryItemModel {
  final int? id;
  final String name;
  final String? category;
  final String? unitOfMeasure;
  final int quantityOnHand;
  final int reorderLevel;
  final String? supplier;
  final String? expiryDate;

  InventoryItemModel({
    this.id,
    required this.name,
    this.category,
    this.unitOfMeasure,
    required this.quantityOnHand,
    required this.reorderLevel,
    this.supplier,
    this.expiryDate,
  });

  factory InventoryItemModel.fromJson(Map<String, dynamic> json) => InventoryItemModel(
        id: json['id'],
        name: json['name'] ?? '',
        category: json['category'],
        unitOfMeasure: json['unitOfMeasure'],
        quantityOnHand: json['quantityOnHand'] ?? 0,
        reorderLevel: json['reorderLevel'] ?? 0,
        supplier: json['supplier'],
        expiryDate: json['expiryDate'],
      );

  Map<String, dynamic> toJson() => {
        'name': name,
        'category': category,
        'unitOfMeasure': unitOfMeasure,
        'quantityOnHand': quantityOnHand,
        'reorderLevel': reorderLevel,
        'supplier': supplier,
        'expiryDate': expiryDate,
      };

  bool get isLowStock => quantityOnHand <= reorderLevel;
}
