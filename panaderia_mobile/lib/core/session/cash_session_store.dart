import 'package:flutter/foundation.dart';

class CashSessionStore extends ChangeNotifier {
  int? _sessionId;
  String? _cashBoxName;

  int? get sessionId => _sessionId;
  String? get cashBoxName => _cashBoxName;
  bool get hasOpenSession => _sessionId != null;

  void setOpenSession({required int sessionId, required String cashBoxName}) {
    _sessionId = sessionId;
    _cashBoxName = cashBoxName;
    notifyListeners();
  }

  void clear() {
    if (_sessionId == null && _cashBoxName == null) return;
    _sessionId = null;
    _cashBoxName = null;
    notifyListeners();
  }
}
