import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../../../core/session/cash_session_store.dart';
import '../models/cash_box.dart';
import '../models/cash_session.dart';
import '../models/cash_summary.dart';
import '../repositories/cash_repository.dart';

class CashViewModel extends ChangeNotifier {
  CashViewModel(this._repository, this._cashSessionStore);

  final CashRepository _repository;
  final CashSessionStore _cashSessionStore;

  bool _loading = false;
  bool _saving = false;
  String? _error;
  List<CashBox> _cashBoxes = <CashBox>[];
  CashSession? _openSession;
  CashSummary? _summary;

  bool get loading => _loading;
  bool get saving => _saving;
  String? get error => _error;
  List<CashBox> get cashBoxes => List.unmodifiable(_cashBoxes);
  CashSession? get openSession => _openSession;
  CashSummary? get summary => _summary;
  bool get hasOpenSession => _openSession != null;

  Future<void> loadStatus() async {
    _loading = true;
    _error = null;
    notifyListeners();
    try {
      _cashBoxes = await _repository.listCashBoxes();
      _openSession = null;
      _summary = null;
      for (final cashBox in _cashBoxes) {
        final session = await _repository.getOpenSession(cashBox.id);
        if (session != null && session.isOpen) {
          _openSession = session;
          _cashSessionStore.setOpenSession(
            sessionId: session.id,
            cashBoxName: session.cashBoxName,
          );
          _summary = await _repository.getSummary(session.id);
          break;
        }
      }
      if (_openSession == null) _cashSessionStore.clear();
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo consultar el estado de caja.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> open({
    required int cashBoxId,
    required double initialAmount,
    String? observation,
  }) async {
    if (cashBoxId <= 0 || initialAmount < 0) {
      _error = 'Seleccione una caja e ingrese un saldo inicial valido.';
      notifyListeners();
      return false;
    }
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      _openSession = await _repository.open(
        cashBoxId: cashBoxId,
        initialAmount: initialAmount,
        observation: observation,
      );
      _cashSessionStore.setOpenSession(
        sessionId: _openSession!.id,
        cashBoxName: _openSession!.cashBoxName,
      );
      _summary = await _repository.getSummary(_openSession!.id);
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo abrir la caja.';
      return false;
    } finally {
      _saving = false;
      notifyListeners();
    }
  }

  Future<bool> close({
    required double countedAmount,
    String? observation,
  }) async {
    final session = _openSession;
    if (session == null || countedAmount < 0) {
      _error = 'Ingrese un monto contado valido.';
      notifyListeners();
      return false;
    }
    _saving = true;
    _error = null;
    notifyListeners();
    try {
      await _repository.close(
        sessionId: session.id,
        countedAmount: countedAmount,
        observation: observation,
      );
      _openSession = null;
      _summary = null;
      _cashSessionStore.clear();
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo cerrar la caja.';
      return false;
    } finally {
      _saving = false;
      notifyListeners();
    }
  }
}
