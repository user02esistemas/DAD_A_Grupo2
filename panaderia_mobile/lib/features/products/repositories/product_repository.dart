import '../../../core/network/api_client.dart';
import '../models/product.dart';

class ProductRepository {
  ProductRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<List<Product>> list({String? search}) async {
    final query = search == null || search.trim().isEmpty ? '' : '?texto=${Uri.encodeQueryComponent(search.trim())}';
    final data = await _apiClient.get('/api/productos$query');
    if (data is! List) return <Product>[];
    return data.whereType<Map<String, dynamic>>().map(Product.fromJson).toList();
  }
}
