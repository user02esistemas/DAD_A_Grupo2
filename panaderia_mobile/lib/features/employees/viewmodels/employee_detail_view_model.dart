import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/employee.dart';
import '../repositories/employee_repository.dart';

class EmployeeDetailViewModel extends ChangeNotifier {
  EmployeeDetailViewModel(this._repository);

  final EmployeeRepository _repository;

  bool _loading = false;
  bool _changingStatus = false;
  String? _error;
  Employee? _employee;

  bool get loading => _loading;
  bool get changingStatus => _changingStatus;
  String? get error => _error;
  Employee? get employee => _employee;

  Future<void> load(int employeeId) async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      _employee = await _repository.getById(employeeId);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo cargar el trabajador.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> changeStatus({required bool activate}) async {
    final employee = _employee;
    if (employee == null) return false;
    _changingStatus = true;
    _error = null;
    notifyListeners();
    try {
      if (activate) {
        await _repository.activate(employee.trabajadorId);
      } else {
        await _repository.deactivate(employee.trabajadorId);
      }
      _employee = await _repository.getById(employee.trabajadorId);
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = activate
          ? 'No se pudo activar el trabajador.'
          : 'No se pudo desactivar el trabajador.';
      return false;
    } finally {
      _changingStatus = false;
      notifyListeners();
    }
  }
}
