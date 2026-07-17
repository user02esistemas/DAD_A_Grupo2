import '../../../core/models/page_result.dart';
import '../../../core/network/api_client.dart';
import '../../clients/models/document_type.dart';
import '../models/employee.dart';
import '../models/position.dart';

class EmployeeRepository {
  EmployeeRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<PageResult<Employee>> listPage({
    String search = '',
    int? positionId,
    String status = 'activos',
    String sort = 'trabajadorId',
    String direction = 'desc',
    int page = 1,
    int size = 5,
  }) async {
    final parameters = <String, String>{
      'page': '$page',
      'size': '$size',
      'estado': status,
      'sort': sort,
      'dir': direction,
      if (search.trim().isNotEmpty) 'texto': search.trim(),
      if (positionId != null) 'cargoId': '$positionId',
    };
    final query = Uri(queryParameters: parameters).query;
    final data = await _apiClient.get('/api/trabajadores?$query');
    if (data is! Map<String, dynamic>) {
      return const PageResult<Employee>(
        items: <Employee>[],
        page: 1,
        size: 5,
        total: 0,
        totalPages: 0,
      );
    }
    final rawItems = data['items'];
    final items = rawItems is List
        ? rawItems
              .whereType<Map<String, dynamic>>()
              .map(Employee.fromJson)
              .toList()
        : <Employee>[];
    return PageResult<Employee>(
      items: items,
      page: (data['page'] as num?)?.toInt() ?? page,
      size: (data['size'] as num?)?.toInt() ?? size,
      total: (data['total'] as num?)?.toInt() ?? items.length,
      totalPages: (data['totalPages'] as num?)?.toInt() ?? 0,
    );
  }

  Future<Employee> getById(int employeeId) async {
    final data = await _apiClient.get('/api/trabajadores/$employeeId');
    return Employee.fromJson(data as Map<String, dynamic>);
  }

  Future<Employee> create(Employee employee) async {
    final data = await _apiClient.post(
      '/api/trabajadores',
      body: employee.toRequestJson(),
    );
    return Employee.fromJson(data as Map<String, dynamic>);
  }

  Future<Employee> update(Employee employee) async {
    final data = await _apiClient.put(
      '/api/trabajadores/${employee.trabajadorId}',
      body: employee.toRequestJson(),
    );
    return Employee.fromJson(data as Map<String, dynamic>);
  }

  Future<void> deactivate(int employeeId) async {
    await _apiClient.delete('/api/trabajadores/$employeeId');
  }

  Future<void> activate(int employeeId) async {
    await _apiClient.put('/api/trabajadores/$employeeId/activar');
  }

  Future<List<DocumentType>> listDocumentTypes() async {
    final data = await _apiClient.get('/api/catalogos/tipos-documento');
    if (data is! List) return <DocumentType>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(DocumentType.fromJson)
        .where((type) => type.tipoDocumentoId > 0)
        .toList();
  }

  Future<List<Position>> listPositions() async {
    final data = await _apiClient.get('/api/catalogos/cargos');
    if (data is! List) return <Position>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(Position.fromJson)
        .where((position) => position.cargoId > 0)
        .toList();
  }
}
