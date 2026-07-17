import '../../../core/network/api_client.dart';
import '../../../core/models/page_result.dart';
import '../models/product.dart';
import '../models/product_option.dart';
import '../models/product_price.dart';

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

  Future<PageResult<Product>> listPage({
    String? search,
    int page = 1,
    int size = 5,
  }) async {
    final parameters = <String, String>{
      'page': '$page',
      'size': '$size',
      if (search != null && search.trim().isNotEmpty) 'texto': search.trim(),
    };
    final query = Uri(queryParameters: parameters).query;
    final data = await _apiClient.get('/api/productos?$query');
    if (data is! Map<String, dynamic>) {
      return const PageResult<Product>(
        items: <Product>[],
        page: 1,
        size: 5,
        total: 0,
        totalPages: 0,
      );
    }

    final rawItems = data['items'];
    final items = rawItems is List
        ? rawItems
              .whereType<Map<String, dynamic>>()
              .map(Product.fromJson)
              .toList()
        : <Product>[];
    return PageResult<Product>(
      items: items,
      page: (data['page'] as num?)?.toInt() ?? page,
      size: (data['size'] as num?)?.toInt() ?? size,
      total: (data['total'] as num?)?.toInt() ?? items.length,
      totalPages: (data['totalPages'] as num?)?.toInt() ?? 1,
    );
  }

  Future<Product> getById(int productId) async {
    final data = await _apiClient.get('/api/productos/$productId');
    return Product.fromJson(data as Map<String, dynamic>);
  }

  Future<int> getStock(int productId) async {
    final data = await _apiClient.get('/api/productos/$productId/stock');
    return (data as num?)?.toInt() ?? 0;
  }

  Future<Product> create(Product product) async {
    final data = await _apiClient.post(
      '/api/productos',
      body: product.toRequestJson(),
    );
    return Product.fromJson(data as Map<String, dynamic>);
  }

  Future<Product> update(Product product) async {
    final data = await _apiClient.put(
      '/api/productos/${product.productoId}',
      body: product.toRequestJson(),
    );
    return Product.fromJson(data as Map<String, dynamic>);
  }

  Future<void> delete(int productId) async {
    await _apiClient.delete('/api/productos/$productId');
  }

  Future<int> updateStock(int productId, int stock) async {
    final data = await _apiClient.put(
      '/api/productos/$productId/stock',
      body: {'stock': stock},
    );
    return (data as num?)?.toInt() ?? stock;
  }

  Future<List<ProductOption>> listPriceTypes() async {
    final data = await _apiClient.get('/api/catalogos/nombres-precio');
    if (data is! List) return <ProductOption>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(
          (item) => ProductOption(
            id: (item['nombreId'] as num?)?.toInt() ?? 0,
            label: item['nombre']?.toString() ?? '',
          ),
        )
        .where((option) => option.id > 0 && option.label.trim().isNotEmpty)
        .toList();
  }

  Future<ProductPrice> createPrice(int productId, ProductPrice price) async {
    final data = await _apiClient.post(
      '/api/productos/$productId/precios',
      body: price.toRequestJson(),
    );
    return ProductPrice.fromJson(data as Map<String, dynamic>);
  }

  Future<ProductPrice> updatePrice(int productId, ProductPrice price) async {
    final data = await _apiClient.put(
      '/api/productos/$productId/precios/${price.precioId}',
      body: price.toRequestJson(),
    );
    return ProductPrice.fromJson(data as Map<String, dynamic>);
  }

  Future<void> deletePrice(int productId, int priceId) async {
    await _apiClient.delete('/api/productos/$productId/precios/$priceId');
  }
}
