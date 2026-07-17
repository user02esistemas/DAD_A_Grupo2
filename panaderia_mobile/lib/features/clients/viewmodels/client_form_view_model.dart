import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../models/client.dart';
import '../models/document_type.dart';
import '../repositories/client_repository.dart';

class ClientFormViewModel extends ChangeNotifier {
  ClientFormViewModel(this._repository);

  final ClientRepository _repository;

  bool _loading = false;
  bool _saving = false;
  String? _error;
  Client? _client;
  List<DocumentType> _documentTypes = <DocumentType>[];

  bool get loading => _loading;
  bool get saving => _saving;
  String? get error => _error;
  Client? get client => _client;
  List<DocumentType> get documentTypes => _documentTypes;

  Future<void> load({int? clientId}) async {
    _loading = true;
    _error = null;
    notifyListeners();

    try {
      if (clientId == null) {
        _documentTypes = await _repository.listDocumentTypes();
      } else {
        final results = await Future.wait<Object>([
          _repository.listDocumentTypes(),
          _repository.getById(clientId),
        ]);
        _documentTypes = results[0] as List<DocumentType>;
        _client = results[1] as Client;
      }
      if (_documentTypes.isEmpty) {
        _error = 'No hay tipos de documento disponibles.';
      }
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudo preparar el formulario de cliente.';
    } finally {
      _loading = false;
      notifyListeners();
    }
  }

  Future<bool> save(Client client) async {
    _saving = true;
    _error = null;
    notifyListeners();

    try {
      _client = client.clienteId > 0
          ? await _repository.update(client)
          : await _repository.create(client);
      return true;
    } on ApiException catch (error) {
      _error = error.message;
      return false;
    } catch (_) {
      _error = 'No se pudo guardar el cliente.';
      return false;
    } finally {
      _saving = false;
      notifyListeners();
    }
  }
}
