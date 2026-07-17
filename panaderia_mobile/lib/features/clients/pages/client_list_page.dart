import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../../core/widgets/pagination_controls.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/client.dart';
import '../viewmodels/client_list_view_model.dart';

class ClientListPage extends StatefulWidget {
  const ClientListPage({super.key});

  @override
  State<ClientListPage> createState() => _ClientListPageState();
}

class _ClientListPageState extends State<ClientListPage> {
  final _searchController = TextEditingController();

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ClientListViewModel>();
    final permissions = context.read<PermissionService>();
    final canCreate = permissions.has('clientes.crear');
    final canEdit = permissions.has('clientes.editar');

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Clientes'),
            Text(
              'Directorio comercial',
              style: TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
            ),
          ],
        ),
      ),
      drawer: const MainDrawer(currentRoute: '/clients'),
      floatingActionButton: canCreate
          ? SafeArea(
              child: FloatingActionButton(
                tooltip: 'Agregar cliente',
                onPressed: () => _openForm(context, viewModel),
                child: const Icon(Icons.person_add_alt_1),
              ),
            )
          : null,
      floatingActionButtonLocation: FloatingActionButtonLocation.endFloat,
      body: SafeArea(
        top: false,
        child: RefreshIndicator(
          onRefresh: () => _load(viewModel),
          child: ListView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 112),
            children: [
              _ClientHeader(total: viewModel.total),
              const SizedBox(height: 16),
              TextField(
                controller: _searchController,
                textInputAction: TextInputAction.search,
                decoration: InputDecoration(
                  labelText: 'Buscar clientes',
                  hintText: 'Nombre, apellido o documento',
                  prefixIcon: const Icon(Icons.search),
                  suffixIcon: _searchController.text.isEmpty
                      ? IconButton(
                          tooltip: 'Buscar',
                          onPressed: () => _load(viewModel),
                          icon: const Icon(Icons.arrow_forward),
                        )
                      : IconButton(
                          tooltip: 'Limpiar búsqueda',
                          onPressed: () {
                            _searchController.clear();
                            setState(() {});
                            viewModel.loadClients();
                          },
                          icon: const Icon(Icons.close),
                        ),
                ),
                onChanged: (_) => setState(() {}),
                onSubmitted: (_) => _load(viewModel),
              ),
              const SizedBox(height: 20),
              if (viewModel.loading)
                const SizedBox(
                  height: 360,
                  child: LoadingView(message: 'Cargando clientes...'),
                )
              else if (viewModel.error != null)
                _ClientError(
                  message: viewModel.error!,
                  onRetry: () => _load(viewModel),
                )
              else if (viewModel.clients.isEmpty)
                const SizedBox(
                  height: 320,
                  child: EmptyState(
                    title: 'No encontramos clientes',
                    message:
                        'Prueba con otra búsqueda o registra un nuevo cliente.',
                    icon: Icons.people_outline,
                  ),
                )
              else ...[
                Text(
                  '${viewModel.total} clientes',
                  style: Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 10),
                ...viewModel.clients.map(
                  (client) => _ClientCard(
                    client: client,
                    onEdit: canEdit
                        ? () => _openForm(
                            context,
                            viewModel,
                            clientId: client.clienteId,
                          )
                        : null,
                  ),
                ),
                PaginationControls(
                  currentPage: viewModel.page,
                  totalPages: viewModel.totalPages,
                  onPrevious: viewModel.page > 1
                      ? viewModel.previousPage
                      : null,
                  onNext: viewModel.page < viewModel.totalPages
                      ? viewModel.nextPage
                      : null,
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }

  Future<void> _load(ClientListViewModel viewModel) {
    FocusScope.of(context).unfocus();
    return viewModel.loadClients(search: _searchController.text);
  }

  Future<void> _openForm(
    BuildContext context,
    ClientListViewModel viewModel, {
    int? clientId,
  }) async {
    final route = clientId == null ? '/clients/new' : '/clients/$clientId/edit';
    final saved = await context.push<bool>(route);
    if (saved == true && mounted) {
      await _load(viewModel);
    }
  }
}

class _ClientHeader extends StatelessWidget {
  const _ClientHeader({required this.total});

  final int total;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: colors.primaryContainer,
        borderRadius: BorderRadius.circular(24),
      ),
      child: Row(
        children: [
          Container(
            height: 54,
            width: 54,
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(18),
            ),
            child: Icon(
              Icons.groups_2_outlined,
              color: colors.primary,
              size: 29,
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  'Directorio de clientes',
                  style: TextStyle(
                    color: colors.onPrimaryContainer,
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  '$total registros disponibles',
                  style: TextStyle(
                    color: colors.onPrimaryContainer.withValues(alpha: 0.75),
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _ClientCard extends StatelessWidget {
  const _ClientCard({required this.client, required this.onEdit});

  final Client client;
  final VoidCallback? onEdit;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Row(
          children: [
            CircleAvatar(
              radius: 27,
              backgroundColor: Theme.of(context).colorScheme.primaryContainer,
              child: Text(
                client.iniciales,
                style: TextStyle(
                  color: Theme.of(context).colorScheme.onPrimaryContainer,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ),
            const SizedBox(width: 14),
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    client.nombreCompleto,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(
                      fontSize: 16,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 5),
                  Text(
                    '${client.tipoDocumentoNombre ?? 'Documento'} · ${client.numeroDocumento}',
                    style: Theme.of(context).textTheme.bodyMedium,
                  ),
                  if (client.telefono != null || client.email != null) ...[
                    const SizedBox(height: 7),
                    Text(
                      client.telefono ?? client.email!,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ],
                ],
              ),
            ),
            if (onEdit != null)
              IconButton(
                tooltip: 'Editar cliente',
                onPressed: onEdit,
                icon: const Icon(Icons.edit_outlined),
              ),
          ],
        ),
      ),
    );
  }
}

class _ClientError extends StatelessWidget {
  const _ClientError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 340,
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          EmptyState(
            title: 'No se pudo cargar',
            message: message,
            icon: Icons.cloud_off_outlined,
          ),
          FilledButton.icon(
            onPressed: onRetry,
            icon: const Icon(Icons.refresh),
            label: const Text('Reintentar'),
          ),
        ],
      ),
    );
  }
}
