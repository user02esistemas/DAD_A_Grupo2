import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/client.dart';
import '../repositories/client_repository.dart';

class ClientListViewModel extends ChangeNotifier {
  ClientListViewModel(this._repository);

  final ClientRepository _repository;

  bool _loading = false;
  String? _error;
  List<Client> _allClients = <Client>[];
  int _page = 1;

  static const int pageSize = 5;

  bool get loading => _loading;
  String? get error => _error;
  List<Client> get clients {
    if (_allClients.isEmpty) return const <Client>[];
    final start = (_page - 1) * pageSize;
    final end = (start + pageSize).clamp(0, _allClients.length).toInt();
    return _allClients.sublist(start, end);
  }

  int get page => _page;
  int get total => _allClients.length;
  int get totalPages =>
      _allClients.isEmpty ? 0 : (_allClients.length / pageSize).ceil();

  Future<void> loadClients({String? search}) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      _allClients = await _repository.list(search: search);
      _page = 1;
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudieron cargar los clientes.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  void nextPage() {
    if (_page >= totalPages) return;
    _page++;
    notifyListeners();
  }

  void previousPage() {
    if (_page <= 1) return;
    _page--;
    notifyListeners();
  }
}
