import '../../../core/network/api_client.dart';
import '../models/dashboard_data.dart';

class DashboardRepository {
  DashboardRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<DashboardData> getDashboard() async {
    final data = await _apiClient.get('/api/reportes/dashboard');
    return DashboardData.fromJson(Map<String, dynamic>.from(data as Map));
  }
}
