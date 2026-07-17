import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../../clients/models/document_type.dart';
import '../models/employee.dart';
import '../models/position.dart';
import '../repositories/employee_repository.dart';

class EmployeeFormViewModel extends ChangeNotifier {
  EmployeeFormViewModel(this._repository);

  final EmployeeRepository _repository;

  bool _loading = false;
  bool _saving = false;
  String? _error;
  Employee? _employee;
  List<DocumentType> _documentTypes = <DocumentType>[];
  List<Position> _positions = <Position>[];

  bool get loading => _loading;
  bool get saving => _saving;
  String? get error => _error;
  Employee? get employee => _employee;
  List<DocumentType> get documentTypes => _documentTypes;
  List<Position> get positions => _positions;

  Future<void> load({int? employeeId}) async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      final futures = <Future<Object>>[
        _repository.listDocumentTypes(),
        _repository.listPositions(),
        if (employeeId != null) _repository.getById(employeeId),
      ];
      final results = await Future.wait<Object>(futures);
      _documentTypes = results[0] as List<DocumentType>;
      _positions = results[1] as List<Position>;
      if (employeeId != null) _employee = results[2] as Employee;
      if (_documentTypes.isEmpty || _positions.isEmpty) {
        _error = 'No hay tipos de documento o cargos disponibles.';
      }
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo preparar el formulario de trabajador.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> save(Employee employee) async {
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      _employee = employee.trabajadorId > 0
          ? await _repository.update(employee)
          : await _repository.create(employee);
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo guardar el trabajador.';
      return false;
    } finally {
      _saving = false;
      notifyListeners();
    }
  }
}
