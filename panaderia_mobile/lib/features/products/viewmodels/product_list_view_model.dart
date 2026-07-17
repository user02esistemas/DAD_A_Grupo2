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
  int _page = 1;
  int _total = 0;
  int _totalPages = 0;
  String _search = '';

  static const int pageSize = 5;

  bool get loading => _loading;
  String? get error => _error;
  List<Product> get products => _products;
  int get page => _page;
  int get total => _total;
  int get totalPages => _totalPages;
  String get search => _search;
  int get lowStockCount =>
      _products.where((product) => product.hasLowStock).length;

  Future<void> loadProducts({String? search, int? page}) async {
    _loading = true;
    _error = null;
    if (search != null) {
      _search = search.trim();
    }
    notifyListeners();

    try {
      var result = await _repository.listPage(
        search: _search,
        page: page ?? _page,
        size: pageSize,
      );
      if (result.items.isEmpty &&
          result.total > 0 &&
          result.page > result.totalPages) {
        result = await _repository.listPage(
          search: _search,
          page: result.totalPages,
          size: pageSize,
        );
      }
      _products = result.items;
      _page = result.page;
      _total = result.total;
      _totalPages = result.totalPages;
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudieron cargar los productos.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<void> searchProducts(String value) {
    return loadProducts(search: value, page: 1);
  }

  Future<void> nextPage() {
    if (_page >= _totalPages) return Future<void>.value();
    return loadProducts(page: _page + 1);
  }

  Future<void> previousPage() {
    if (_page <= 1) return Future<void>.value();
    return loadProducts(page: _page - 1);
  }

  Future<void> refreshAfterMutation({bool created = false}) {
    return loadProducts(page: created ? 1 : _page);
  }
}
