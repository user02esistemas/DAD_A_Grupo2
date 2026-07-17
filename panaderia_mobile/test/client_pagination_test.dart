import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/core/network/api_client.dart';
import 'package:panaderia_mobile/core/storage/session_storage.dart';
import 'package:panaderia_mobile/features/clients/models/client.dart';
import 'package:panaderia_mobile/features/clients/repositories/client_repository.dart';
import 'package:panaderia_mobile/features/clients/viewmodels/client_list_view_model.dart';

void main() {
  test('Client list paginates locally in groups of five', () async {
    final viewModel = ClientListViewModel(_FakeClientRepository());

    await viewModel.loadClients();
    expect(viewModel.total, 12);
    expect(viewModel.totalPages, 3);
    expect(viewModel.clients, hasLength(5));
    expect(viewModel.clients.first.clienteId, 1);

    viewModel.nextPage();
    expect(viewModel.page, 2);
    expect(viewModel.clients.first.clienteId, 6);

    viewModel.nextPage();
    expect(viewModel.page, 3);
    expect(viewModel.clients, hasLength(2));

    viewModel.previousPage();
    expect(viewModel.page, 2);
  });
}

class _FakeClientRepository extends ClientRepository {
  _FakeClientRepository()
    : super(apiClient: ApiClient(sessionStorage: const SessionStorage()));

  @override
  Future<List<Client>> list({String? search}) async {
    return List<Client>.generate(
      12,
      (index) => Client(
        clienteId: index + 1,
        personaId: index + 101,
        nombre: 'Cliente',
        apellido: '${index + 1}',
        tipoDocumentoId: 1,
        numeroDocumento: '${10000000 + index}',
      ),
    );
  }
}
