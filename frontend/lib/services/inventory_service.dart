import '../models/inventory_item.dart';
import 'api_client.dart';

class InventoryService {
  Future<List<InventoryItemModel>> list({String? query}) async {
    final data = await ApiClient.get('/inventory', query: {
      if (query != null && query.isNotEmpty) 'q': query,
      'size': '50',
    });
    final content = data['content'] as List;
    return content.map((e) => InventoryItemModel.fromJson(e)).toList();
  }

  Future<InventoryItemModel> create(InventoryItemModel item) async {
    final data = await ApiClient.post('/inventory', item.toJson());
    return InventoryItemModel.fromJson(data);
  }

  Future<void> stockIn(int id, int quantity, {String? reference}) async {
    await ApiClient.post('/inventory/$id/stock-in', {'quantity': quantity, 'reference': reference});
  }

  Future<void> stockOut(int id, int quantity, {String? reference}) async {
    await ApiClient.post('/inventory/$id/stock-out', {'quantity': quantity, 'reference': reference});
  }
}
