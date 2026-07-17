import 'package:flutter/foundation.dart';

import '../../../core/models/page_result.dart';
import '../../../core/network/api_exception.dart';
import '../models/product.dart';
import '../models/product_option.dart';
import '../models/product_price.dart';
import '../repositories/product_repository.dart';

class ProductFormViewModel extends ChangeNotifier {
  ProductFormViewModel(this._repository);

  final ProductRepository _repository;

  bool _loading = false;
  bool _saving = false;
  String? _error;
  Product? _product;
  List<ProductOption> _categories = <ProductOption>[];
  List<ProductOption> _units = <ProductOption>[];
  List<ProductOption> _priceTypes = <ProductOption>[];

  bool get loading => _loading;
  bool get saving => _saving;
  String? get error => _error;
  Product? get product => _product;
  List<ProductOption> get categories => _categories;
  List<ProductOption> get units => _units;
  List<ProductOption> get priceTypes => _priceTypes;

  Future<void> load({int? productId}) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      final referencesFuture = _repository.listPage(page: 1, size: 100);
      final priceTypesFuture = _repository.listPriceTypes();
      if (productId == null) {
        final results = await Future.wait<Object>([
          referencesFuture,
          priceTypesFuture,
        ]);
        final references = results[0] as PageResult<Product>;
        _priceTypes = results[1] as List<ProductOption>;
        _setOptions(references.items);
      } else {
        final results = await Future.wait<Object>([
          referencesFuture,
          priceTypesFuture,
          _repository.getById(productId),
        ]);
        final references = results[0] as PageResult<Product>;
        _priceTypes = results[1] as List<ProductOption>;
        _product = results[2] as Product;
        _setOptions(<Product>[...references.items, _product!]);
      }

      if (_categories.isEmpty || _units.isEmpty) {
        _error =
            'No hay categorías o unidades disponibles en los productos actuales.';
      } else if (_priceTypes.isEmpty) {
        _error = 'No hay tipos de precio disponibles en el catálogo.';
      }
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo preparar el formulario de producto.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> save(Product product, List<ProductPrice> prices) async {
    _saving = true;
    _error = null;
    notifyListeners();
    var productSaved = false;
    try {
      final originalPrices = _product?.precios ?? const <ProductPrice>[];
      final savedProduct = product.productoId > 0
          ? await _repository.update(product)
          : await _repository.create(product);
      productSaved = true;
      _product = savedProduct;
      await _syncPrices(
        productId: savedProduct.productoId,
        originalPrices: originalPrices,
        currentPrices: prices,
      );
      return true;
    } on ApiException catch (error) {
      _error = productSaved
          ? 'El producto se guardó, pero no se pudieron sincronizar sus precios: ${error.message}'
          : error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo guardar el producto.';
      return false;
    } finally {
      _saving = false;
      notifyListeners();
    }
  }

  Future<void> _syncPrices({
    required int productId,
    required List<ProductPrice> originalPrices,
    required List<ProductPrice> currentPrices,
  }) async {
    final currentIds = currentPrices
        .where((price) => price.precioId > 0)
        .map((price) => price.precioId)
        .toSet();

    for (final original in originalPrices) {
      if (original.precioId > 0 && !currentIds.contains(original.precioId)) {
        await _repository.deletePrice(productId, original.precioId);
      }
    }

    for (final price in currentPrices) {
      if (price.precioId > 0) {
        await _repository.updatePrice(productId, price);
      } else {
        await _repository.createPrice(productId, price);
      }
    }
  }

  void _setOptions(List<Product> products) {
    final categories = <int, String>{};
    final units = <int, String>{};
    for (final product in products) {
      final categoryId = product.categoriaId;
      if (categoryId != null && categoryId > 0) {
        categories[categoryId] =
            product.categoriaNombre?.trim().isNotEmpty == true
            ? product.categoriaNombre!
            : 'Categoría $categoryId';
      }
      final unitId = product.unidadMedidaId;
      if (unitId != null && unitId > 0) {
        units[unitId] = product.unitLabel;
      }
    }
    _categories =
        categories.entries
            .map((entry) => ProductOption(id: entry.key, label: entry.value))
            .toList()
          ..sort((a, b) => a.label.compareTo(b.label));
    _units =
        units.entries
            .map((entry) => ProductOption(id: entry.key, label: entry.value))
            .toList()
          ..sort((a, b) => a.label.compareTo(b.label));
  }
}
