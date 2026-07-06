import '../../../core/network/api_client.dart';
import '../../../core/session/session_manager.dart';
import '../models/session.dart';

class AuthRepository {
  AuthRepository({required ApiClient apiClient, required SessionManager sessionManager})
      : _apiClient = apiClient,
        _sessionManager = sessionManager;

  final ApiClient _apiClient;
  final SessionManager _sessionManager;

  Future<Session> login(String nombreUsuario, String password) async {
    final data = await _apiClient.post(
      '/api/auth/login',
      body: {
        'nombreUsuario': nombreUsuario,
        'password': password,
      },
    );
    final session = Session.fromJson(data as Map<String, dynamic>);
    await _sessionManager.saveSession(session);
    return session;
  }

  Future<void> logout() => _sessionManager.logout();
}
