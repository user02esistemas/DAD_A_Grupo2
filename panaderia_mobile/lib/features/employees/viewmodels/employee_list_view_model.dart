import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/employee.dart';
import '../models/position.dart';
import '../repositories/employee_repository.dart';

class EmployeeListViewModel extends ChangeNotifier {
  EmployeeListViewModel(this._repository);

  final EmployeeRepository _repository;

  static const int pageSize = 5;

  bool _loading = false;
  String? _error;
  List<Employee> _employees = <Employee>[];
  List<Position> _positions = <Position>[];
  int _page = 1;
  int _total = 0;
  int _totalPages = 0;
  String _search = '';
  int? _positionId;
  String _status = 'activos';
  String _sort = 'trabajadorId';
  String _direction = 'desc';

  bool get loading => _loading;
  String? get error => _error;
  List<Employee> get employees => _employees;
  List<Position> get positions => _positions;
  int get page => _page;
  int get total => _total;
  int get totalPages => _totalPages;
  String get search => _search;
  int? get positionId => _positionId;
  String get status => _status;
  String get sort => _sort;
  String get direction => _direction;

  Future<void> initialize() async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      _positions = await _repository.listPositions();
      await _loadPage(page: 1, notifyLoading: false);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo preparar el listado de trabajadores.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<void> loadEmployees({int? page}) async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      await _loadPage(page: page ?? _page, notifyLoading: false);
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudieron cargar los trabajadores.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<void> _loadPage({required int page, bool notifyLoading = true}) async {
    if (notifyLoading) {
      _loading = true;
      _error = null;
      notifyListeners();
    }
    var result = await _repository.listPage(
      search: _search,
      positionId: _positionId,
      status: _status,
      sort: _sort,
      direction: _direction,
      page: page,
      size: pageSize,
    );
    if (result.items.isEmpty && result.total > 0 && page > result.totalPages) {
      result = await _repository.listPage(
        search: _search,
        positionId: _positionId,
        status: _status,
        sort: _sort,
        direction: _direction,
        page: result.totalPages,
        size: pageSize,
      );
    }
    _employees = result.items;
    _page = result.page;
    _total = result.total;
    _totalPages = result.totalPages;
  }

  Future<void> searchEmployees(String value) {
    _search = value.trim();
    return loadEmployees(page: 1);
  }

  Future<void> setPosition(int? value) {
    _positionId = value;
    return loadEmployees(page: 1);
  }

  Future<void> setStatus(String value) {
    _status = value;
    return loadEmployees(page: 1);
  }

  Future<void> setSort(String value) {
    _sort = value;
    return loadEmployees(page: 1);
  }

  Future<void> toggleDirection() {
    _direction = _direction == 'asc' ? 'desc' : 'asc';
    return loadEmployees(page: 1);
  }

  Future<void> nextPage() {
    if (_page >= _totalPages) return Future<void>.value();
    return loadEmployees(page: _page + 1);
  }

  Future<void> previousPage() {
    if (_page <= 1) return Future<void>.value();
    return loadEmployees(page: _page - 1);
  }
}
