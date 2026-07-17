import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/dashboard_data.dart';
import '../repositories/dashboard_repository.dart';

class DashboardViewModel extends ChangeNotifier {
  DashboardViewModel(this._repository, {required this.canLoad});

  final DashboardRepository _repository;
  final bool canLoad;

  bool _loading = false;
  String? _error;
  DashboardData? _data;

  bool get loading => _loading;
  String? get error => _error;
  DashboardData? get data => _data;

  Future<void> load() async {
    if (!canLoad) return;

    _loading = true;
    _error = null;
    notifyListeners();

    try {
      _data = await _repository.getDashboard();
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo cargar la información del dashboard.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<void> refresh() => load();
}
