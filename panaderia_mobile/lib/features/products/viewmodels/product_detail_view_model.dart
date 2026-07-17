import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/product.dart';
import '../repositories/product_repository.dart';

class ProductDetailViewModel extends ChangeNotifier {
  ProductDetailViewModel(this._repository);

  final ProductRepository _repository;

  bool _loading = false;
  bool _deleting = false;
  String? _error;
  Product? _product;
  int? _stock;

  bool get loading => _loading;
  bool get deleting => _deleting;
  String? get error => _error;
  Product? get product => _product;
  int? get stock => _stock;

  Future<void> load(int productId) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      final results = await Future.wait<Object>([
        _repository.getById(productId),
        _repository.getStock(productId),
      ]);
      _product = results[0] as Product;
      _stock = results[1] as int;
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo cargar el detalle del producto.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> deleteProduct() async {
    final product = _product;
    if (product == null) return false;

    _deleting = true;
    _error = null;
    notifyListeners();
    try {
      await _repository.delete(product.productoId);
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo eliminar el producto.';
      return false;
    } finally {
      _deleting = false;
      notifyListeners();
    }
  }
}
