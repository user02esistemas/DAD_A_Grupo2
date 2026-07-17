import '../../../core/network/api_client.dart';
import '../models/cash_box.dart';
import '../models/cash_session.dart';
import '../models/cash_summary.dart';

class CashRepository {
  CashRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<List<CashBox>> listCashBoxes() async {
    final data = await _apiClient.get('/api/caja/cajas');
    if (data is! List) return <CashBox>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(CashBox.fromJson)
        .where((box) => box.id > 0 && box.active)
        .toList();
  }

  Future<CashSession?> getOpenSession(int cashBoxId) async {
    final data = await _apiClient.get(
      '/api/caja/cajas/$cashBoxId/sesion-abierta',
    );
    if (data is! Map<String, dynamic>) return null;
    return CashSession.fromJson(data);
  }

  Future<CashSession> open({
    required int cashBoxId,
    required double initialAmount,
    String? observation,
  }) async {
    final data = await _apiClient.post(
      '/api/caja/sesiones',
      body: {
        'cajaId': cashBoxId,
        'montoInicial': initialAmount,
        'observacionApertura': observation == null || observation.trim().isEmpty
            ? null
            : observation.trim(),
      },
    );
    return CashSession.fromJson(data as Map<String, dynamic>);
  }

  Future<CashSummary> getSummary(int sessionId) async {
    final data = await _apiClient.get('/api/caja/sesiones/$sessionId/resumen');
    return CashSummary.fromJson(data as Map<String, dynamic>);
  }

  Future<CashSession> close({
    required int sessionId,
    required double countedAmount,
    String? observation,
  }) async {
    final data = await _apiClient.put(
      '/api/caja/sesiones/$sessionId/cerrar',
      body: {
        'montoContado': countedAmount,
        'observacionCierre': observation == null || observation.trim().isEmpty
            ? null
            : observation.trim(),
      },
    );
    return CashSession.fromJson(data as Map<String, dynamic>);
  }
}
