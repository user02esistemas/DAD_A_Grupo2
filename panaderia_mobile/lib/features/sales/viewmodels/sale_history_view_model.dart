// lib/features/sales/viewmodels/sale_history_view_model.dart
import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/sale.dart';
import '../repositories/sale_repository.dart';

class SaleHistoryViewModel extends ChangeNotifier {
  SaleHistoryViewModel(this._repository);

  final SaleRepository _repository;

  bool _loading = false;
  String? _error;
  List<Sale> _sales = <Sale>[];

  bool get loading => _loading;
  String? get error => _error;
  List<Sale> get sales => _sales;

  Future<void> loadSales({DateTime? from, DateTime? to}) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      _sales = await _repository.history(from: from, to: to);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo cargar el historial de ventas.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }
}
