import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/product.dart';
import '../repositories/product_repository.dart';

class ProductListViewModel extends ChangeNotifier {
  ProductListViewModel(this._repository);

  final ProductRepository _repository;

  bool _loading = false;
  String? _error;
  List<Product> _products = <Product>[];

  bool get loading => _loading;
  String? get error => _error;
  List<Product> get products => _products;

  Future<void> loadProducts({String? search}) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      _products = await _repository.list(search: search);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudieron cargar los productos.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }
}
