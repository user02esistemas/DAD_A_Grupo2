import 'package:flutter/foundation.dart';

import '../../features/auth/models/session.dart';
import '../storage/session_storage.dart';

class SessionManager extends ChangeNotifier {
  SessionManager(this._storage);

  final SessionStorage _storage;
  Session? _session;
  bool _initialized = false;

  Session? get session => _session;
  bool get initialized => _initialized;
  bool get isAuthenticated => _session?.token.isNotEmpty == true;

  Future<void> loadSession() async {
    _session = await _storage.getSession();
    _initialized = true;
    notifyListeners();
  }

  Future<void> saveSession(Session session) async {
    _session = session;
    await _storage.saveSession(session);
    notifyListeners();
  }

  Future<void> logout() async {
    _session = null;
    await _storage.clear();
    notifyListeners();
  }
}
