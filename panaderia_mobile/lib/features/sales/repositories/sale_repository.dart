import '../../../core/network/api_client.dart';
import '../models/payment_method.dart';
import '../models/sale.dart';
import '../models/sale_detail.dart';
import '../models/voucher_type.dart';
import '../models/product_price.dart';

class SaleRepository {
  SaleRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  /// Registra una venta rapida (POST /api/ventas).
  Future<Sale> register(Sale sale) async {
    final data = await _apiClient.post('/api/ventas', body: sale.toJson());
    return Sale.fromJson(data as Map<String, dynamic>);
  }

  /// Historial de ventas, con rango de fechas opcional (GET /api/ventas).
  Future<List<Sale>> history({DateTime? from, DateTime? to}) async {
    final params = <String>[];
    if (from != null) params.add('fechaInicio=${_formatDate(from)}');
    if (to != null) params.add('fechaFin=${_formatDate(to)}');
    final query = params.isEmpty ? '' : '?${params.join('&')}';

    final data = await _apiClient.get('/api/ventas$query');
    if (data is! List) return <Sale>[];
    return data.whereType<Map<String, dynamic>>().map(Sale.fromJson).toList();
  }

  /// Cabecera de una venta (GET /api/ventas/{id}).
  Future<Sale> getById(int saleId) async {
    final data = await _apiClient.get('/api/ventas/$saleId');
    return Sale.fromJson(data as Map<String, dynamic>);
  }

  /// Detalle de productos de una venta (GET /api/ventas/{id}/detalle).
  Future<List<SaleDetail>> getDetail(int saleId) async {
    final data = await _apiClient.get('/api/ventas/$saleId/detalle');
    if (data is! List) return <SaleDetail>[];
    return data.whereType<Map<String, dynamic>>().map(SaleDetail.fromJson).toList();
  }

  /// Metodos de pago (GET /api/catalogos/metodos-pago).
  Future<List<PaymentMethod>> getPaymentMethods() async {
    final data = await _apiClient.get('/api/catalogos/metodos-pago');
    if (data is! List) return <PaymentMethod>[];
    return data.whereType<Map<String, dynamic>>().map(PaymentMethod.fromJson).toList();
  }

  /// Tipos de comprobante (GET /api/catalogos/comprobantes).
  Future<List<VoucherType>> getVoucherTypes() async {
    final data = await _apiClient.get('/api/catalogos/comprobantes');
    if (data is! List) return <VoucherType>[];
    return data.whereType<Map<String, dynamic>>().map(VoucherType.fromJson).toList();
  }

  /// Precios de un producto (GET /api/productos/{id}/precios).
  Future<List<ProductPrice>> getProductPrices(int productId) async {
    final data = await _apiClient.get('/api/productos/$productId/precios');
    if (data is! List) return <ProductPrice>[];
    return data.whereType<Map<String, dynamic>>().map(ProductPrice.fromJson).toList();
  }

  String _formatDate(DateTime date) {
    final year = date.year.toString().padLeft(4, '0');
    final month = date.month.toString().padLeft(2, '0');
    final day = date.day.toString().padLeft(2, '0');
    return '$year-$month-$day';
  }
}
