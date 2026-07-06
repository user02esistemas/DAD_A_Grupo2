import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../repositories/auth_repository.dart';

class LoginViewModel extends ChangeNotifier {
  LoginViewModel(this._authRepository);

  final AuthRepository _authRepository;
  bool _loading = false;

  bool get loading => _loading;

  Future<String?> login(String nombreUsuario, String password) async {
    _setLoading(true);
    try {
      await _authRepository.login(nombreUsuario, password);
      return null;
    } on ApiException catch (error) {
      return error.message;
    } catch (_) {
      return 'No se pudo iniciar sesión.';
    } finally {
      _setLoading(false);
    }
  }

  void _setLoading(bool value) {
    _loading = value;
    notifyListeners();
  }
}
