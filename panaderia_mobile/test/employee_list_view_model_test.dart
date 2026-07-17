import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/core/models/page_result.dart';
import 'package:panaderia_mobile/core/network/api_client.dart';
import 'package:panaderia_mobile/core/storage/session_storage.dart';
import 'package:panaderia_mobile/features/employees/models/employee.dart';
import 'package:panaderia_mobile/features/employees/models/position.dart';
import 'package:panaderia_mobile/features/employees/repositories/employee_repository.dart';
import 'package:panaderia_mobile/features/employees/viewmodels/employee_list_view_model.dart';

void main() {
  test('Employee list preserves filters and uses backend pagination', () async {
    final repository = _FakeEmployeeRepository();
    final viewModel = EmployeeListViewModel(repository);

    await viewModel.initialize();
    expect(viewModel.total, 12);
    expect(viewModel.totalPages, 3);
    expect(viewModel.employees, hasLength(5));

    await viewModel.setPosition(2);
    await viewModel.setStatus('inactivos');
    await viewModel.setSort('nombre');
    await viewModel.toggleDirection();
    await viewModel.nextPage();

    expect(viewModel.page, 2);
    expect(repository.lastPositionId, 2);
    expect(repository.lastStatus, 'inactivos');
    expect(repository.lastSort, 'nombre');
    expect(repository.lastDirection, 'asc');
  });
}

class _FakeEmployeeRepository extends EmployeeRepository {
  _FakeEmployeeRepository()
    : super(apiClient: ApiClient(sessionStorage: const SessionStorage()));

  int? lastPositionId;
  String? lastStatus;
  String? lastSort;
  String? lastDirection;

  @override
  Future<List<Position>> listPositions() async {
    return const [Position(cargoId: 2, nombre: 'Vendedora')];
  }

  @override
  Future<PageResult<Employee>> listPage({
    String search = '',
    int? positionId,
    String status = 'activos',
    String sort = 'trabajadorId',
    String direction = 'desc',
    int page = 1,
    int size = 5,
  }) async {
    lastPositionId = positionId;
    lastStatus = status;
    lastSort = sort;
    lastDirection = direction;
    final start = (page - 1) * size;
    final end = (start + size).clamp(0, 12);
    final items = <Employee>[];
    for (var index = start; index < end; index++) {
      items.add(
        Employee(
          trabajadorId: index + 1,
          personaId: index + 101,
          nombre: 'Empleado',
          apellido: '${index + 1}',
          tipoDocumentoId: 1,
          numeroDocumento: '${10000000 + index}',
          fechaNacimiento: DateTime(1990, 1, 1),
          cargoId: 2,
          fechaInicio: DateTime(2026, 1, 1),
          salario: 1800,
        ),
      );
    }
    return PageResult<Employee>(
      items: items,
      page: page,
      size: size,
      total: 12,
      totalPages: 3,
    );
  }
}
