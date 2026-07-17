import '../../../core/network/api_client.dart';
import '../models/client.dart';
import '../models/document_type.dart';

class ClientRepository {
  ClientRepository({required ApiClient apiClient}) : _apiClient = apiClient;

  final ApiClient _apiClient;

  Future<List<Client>> list({String? search}) async {
    final query = search == null || search.trim().isEmpty
        ? ''
        : '?texto=${Uri.encodeQueryComponent(search.trim())}';
    final data = await _apiClient.get('/api/clientes$query');
    if (data is! List) return <Client>[];
    return data.whereType<Map<String, dynamic>>().map(Client.fromJson).toList();
  }

  Future<Client> getById(int clientId) async {
    final data = await _apiClient.get('/api/clientes/$clientId');
    return Client.fromJson(data as Map<String, dynamic>);
  }

  Future<Client> create(Client client) async {
    final data = await _apiClient.post(
      '/api/clientes',
      body: client.toRequestJson(),
    );
    return Client.fromJson(data as Map<String, dynamic>);
  }

  Future<Client> update(Client client) async {
    final data = await _apiClient.put(
      '/api/clientes/${client.clienteId}',
      body: client.toRequestJson(),
    );
    return Client.fromJson(data as Map<String, dynamic>);
  }

  Future<List<DocumentType>> listDocumentTypes() async {
    final data = await _apiClient.get('/api/catalogos/tipos-documento');
    if (data is! List) return <DocumentType>[];
    return data
        .whereType<Map<String, dynamic>>()
        .map(DocumentType.fromJson)
        .toList();
  }
}
