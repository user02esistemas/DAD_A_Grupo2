import '../../../core/network/api_client.dart';
import '../models/product.dart';

class ProductRepository {
  ProductRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<List<Product>> list({String? search}) async {
    final query = search == null || search.trim().isEmpty
        ? ''
        : '?texto=${Uri.encodeQueryComponent(search.trim())}';
    final data = await _apiClient.get('/api/productos$query');
    if (data is! List) return <Product>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(Product.fromJson)
        .toList();
  }

  Future<Product> getById(int productId) async {
    final data = await _apiClient.get('/api/productos/$productId');
    return Product.fromJson(data as Map<String, dynamic>);
  }

  Future<int> getStock(int productId) async {
    final data = await _apiClient.get('/api/productos/$productId/stock');
    return (data as num?)?.toInt() ?? 0;
  }
}
