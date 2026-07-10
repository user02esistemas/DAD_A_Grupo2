import '../session/session_manager.dart';

class PermissionService {
  PermissionService(this._sessionManager);

  final SessionManager _sessionManager;

  bool has(String permissionName) {
    return _sessionManager.session?.permissions.any((permission) => permission.nombre == permissionName) ?? false;
  }
}
