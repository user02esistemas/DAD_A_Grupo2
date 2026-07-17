// lib/features/sales/viewmodels/sale_detail_view_model.dart
import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/sale.dart';
import '../models/sale_detail.dart';
import '../repositories/sale_repository.dart';

class SaleDetailViewModel extends ChangeNotifier {
  SaleDetailViewModel(this._repository);

  final SaleRepository _repository;

  bool _loading = false;
  String? _error;
  Sale? _sale;
  List<SaleDetail> _details = <SaleDetail>[];

  bool get loading => _loading;
  String? get error => _error;
  Sale? get sale => _sale;
  List<SaleDetail> get details => _details;

  Future<void> load(int saleId) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      _sale = await _repository.getById(saleId);
      _details = await _repository.getDetail(saleId);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo cargar el detalle de la venta.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }
}
