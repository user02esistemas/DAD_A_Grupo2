import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../../core/widgets/pagination_controls.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/employee.dart';
import '../models/position.dart';
import '../viewmodels/employee_list_view_model.dart';

class EmployeeListPage extends StatefulWidget {
  const EmployeeListPage({super.key});

  @override
  State<EmployeeListPage> createState() => _EmployeeListPageState();
}

class _EmployeeListPageState extends State<EmployeeListPage> {
  final _searchController = TextEditingController();

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<EmployeeListViewModel>();
    final permissions = context.read<PermissionService>();
    final canCreate = permissions.has('trabajadores.crear');

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Trabajadores'),
            Text(
              'Equipo y relaciones laborales',
              style: TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
            ),
          ],
        ),
      ),
      drawer: const MainDrawer(currentRoute: '/employees'),
      floatingActionButton: canCreate
          ? SafeArea(
              child: FloatingActionButton(
                tooltip: 'Registrar trabajador',
                onPressed: () => _openForm(context, viewModel),
                child: const Icon(Icons.person_add_alt_1),
              ),
            )
          : null,
      floatingActionButtonLocation: FloatingActionButtonLocation.endFloat,
      body: SafeArea(
        top: false,
        child: RefreshIndicator(
          onRefresh: viewModel.loadEmployees,
          child: ListView(
            physics: const AlwaysScrollableScrollPhysics(),
            padding: const EdgeInsets.fromLTRB(16, 8, 16, 112),
            children: [
              _EmployeeHeader(total: viewModel.total),
              const SizedBox(height: 16),
              TextField(
                controller: _searchController,
                textInputAction: TextInputAction.search,
                decoration: InputDecoration(
                  labelText: 'Buscar trabajadores',
                  hintText: 'Nombre, documento o cargo',
                  prefixIcon: const Icon(Icons.search),
                  suffixIcon: _searchController.text.isEmpty
                      ? IconButton(
                          tooltip: 'Buscar',
                          onPressed: () => _search(viewModel),
                          icon: const Icon(Icons.arrow_forward),
                        )
                      : IconButton(
                          tooltip: 'Limpiar búsqueda',
                          onPressed: () {
                            _searchController.clear();
                            setState(() {});
                            viewModel.searchEmployees('');
                          },
                          icon: const Icon(Icons.close),
                        ),
                ),
                onChanged: (_) => setState(() {}),
                onSubmitted: (_) => _search(viewModel),
              ),
              const SizedBox(height: 12),
              _FilterPanel(viewModel: viewModel),
              const SizedBox(height: 18),
              if (viewModel.loading)
                const SizedBox(
                  height: 340,
                  child: LoadingView(message: 'Cargando trabajadores...'),
                )
              else if (viewModel.error != null)
                _EmployeeError(
                  message: viewModel.error!,
                  onRetry: viewModel.initialize,
                )
              else if (viewModel.employees.isEmpty)
                const SizedBox(
                  height: 300,
                  child: EmptyState(
                    title: 'No encontramos trabajadores',
                    message: 'Modifica la búsqueda o los filtros aplicados.',
                    icon: Icons.badge_outlined,
                  ),
                )
              else ...[
                Row(
                  children: [
                    Text(
                      '${viewModel.total} resultados',
                      style: Theme.of(context).textTheme.titleMedium?.copyWith(
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    const Spacer(),
                    Text(
                      'Página ${viewModel.page}',
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ],
                ),
                const SizedBox(height: 10),
                ...viewModel.employees.map(
                  (employee) => _EmployeeCard(
                    employee: employee,
                    onTap: () => _openDetail(context, viewModel, employee),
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

  Future<void> _search(EmployeeListViewModel viewModel) {
    FocusScope.of(context).unfocus();
    return viewModel.searchEmployees(_searchController.text);
  }

  Future<void> _openForm(
    BuildContext context,
    EmployeeListViewModel viewModel,
  ) async {
    final changed = await context.push<bool>('/employees/new');
    if (changed == true && mounted) await viewModel.loadEmployees(page: 1);
  }

  Future<void> _openDetail(
    BuildContext context,
    EmployeeListViewModel viewModel,
    Employee employee,
  ) async {
    await context.push<void>('/employees/${employee.trabajadorId}');
    if (mounted) await viewModel.loadEmployees();
  }
}

class _FilterPanel extends StatelessWidget {
  const _FilterPanel({required this.viewModel});

  final EmployeeListViewModel viewModel;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: EdgeInsets.zero,
      clipBehavior: Clip.antiAlias,
      child: ExpansionTile(
        leading: const Icon(Icons.tune),
        title: const Text(
          'Filtros y ordenamiento',
          style: TextStyle(fontWeight: FontWeight.w900),
        ),
        subtitle: Text(_summary()),
        childrenPadding: const EdgeInsets.fromLTRB(16, 0, 16, 18),
        children: [
          DropdownButtonFormField<int>(
            initialValue: viewModel.positionId ?? 0,
            isExpanded: true,
            decoration: const InputDecoration(
              labelText: 'Cargo',
              prefixIcon: Icon(Icons.work_outline),
            ),
            items: [
              const DropdownMenuItem<int>(
                value: 0,
                child: Text('Todos los cargos'),
              ),
              ...viewModel.positions.map(
                (position) => DropdownMenuItem<int>(
                  value: position.cargoId,
                  child: Text(position.nombre),
                ),
              ),
            ],
            onChanged: viewModel.loading
                ? null
                : (value) => viewModel.setPosition(value == 0 ? null : value),
          ),
          const SizedBox(height: 12),
          DropdownButtonFormField<String>(
            initialValue: viewModel.status,
            decoration: const InputDecoration(
              labelText: 'Estado',
              prefixIcon: Icon(Icons.toggle_on_outlined),
            ),
            items: const [
              DropdownMenuItem(value: 'activos', child: Text('Activos')),
              DropdownMenuItem(value: 'inactivos', child: Text('Inactivos')),
              DropdownMenuItem(value: 'todos', child: Text('Todos')),
            ],
            onChanged: viewModel.loading
                ? null
                : (value) {
                    if (value != null) viewModel.setStatus(value);
                  },
          ),
          const SizedBox(height: 12),
          Row(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Expanded(
                child: DropdownButtonFormField<String>(
                  initialValue: viewModel.sort,
                  isExpanded: true,
                  decoration: const InputDecoration(
                    labelText: 'Ordenar por',
                    prefixIcon: Icon(Icons.sort),
                  ),
                  items: const [
                    DropdownMenuItem(
                      value: 'trabajadorId',
                      child: Text('Registro'),
                    ),
                    DropdownMenuItem(value: 'nombre', child: Text('Nombre')),
                    DropdownMenuItem(
                      value: 'numeroDocumento',
                      child: Text('Documento'),
                    ),
                    DropdownMenuItem(
                      value: 'cargoNombre',
                      child: Text('Cargo'),
                    ),
                    DropdownMenuItem(
                      value: 'fechaInicio',
                      child: Text('Fecha de inicio'),
                    ),
                    DropdownMenuItem(value: 'salario', child: Text('Salario')),
                  ],
                  onChanged: viewModel.loading
                      ? null
                      : (value) {
                          if (value != null) viewModel.setSort(value);
                        },
                ),
              ),
              const SizedBox(width: 10),
              IconButton.filledTonal(
                tooltip: viewModel.direction == 'asc'
                    ? 'Orden ascendente'
                    : 'Orden descendente',
                onPressed: viewModel.loading ? null : viewModel.toggleDirection,
                icon: Icon(
                  viewModel.direction == 'asc'
                      ? Icons.arrow_upward
                      : Icons.arrow_downward,
                ),
              ),
            ],
          ),
        ],
      ),
    );
  }

  String _summary() {
    final statusLabel = switch (viewModel.status) {
      'inactivos' => 'Inactivos',
      'todos' => 'Todos',
      _ => 'Activos',
    };
    Position? selected;
    for (final position in viewModel.positions) {
      if (position.cargoId == viewModel.positionId) selected = position;
    }
    return '${selected?.nombre ?? 'Todos los cargos'} · $statusLabel';
  }
}

class _EmployeeHeader extends StatelessWidget {
  const _EmployeeHeader({required this.total});

  final int total;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [colors.primary, const Color(0xFF92400E)],
        ),
        borderRadius: BorderRadius.circular(24),
      ),
      child: Row(
        children: [
          Container(
            height: 54,
            width: 54,
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: 0.16),
              borderRadius: BorderRadius.circular(18),
            ),
            child: const Icon(
              Icons.groups_2_outlined,
              color: Colors.white,
              size: 29,
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'Equipo de trabajo',
                  style: TextStyle(
                    color: Colors.white70,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  '$total trabajadores encontrados',
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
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

class _EmployeeCard extends StatelessWidget {
  const _EmployeeCard({required this.employee, required this.onTap});

  final Employee employee;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final statusColor = employee.activo
        ? Colors.green.shade700
        : Colors.red.shade700;
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              CircleAvatar(
                radius: 28,
                backgroundColor: Theme.of(context).colorScheme.primaryContainer,
                child: Icon(
                  Icons.badge_outlined,
                  color: Theme.of(context).colorScheme.primary,
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      employee.nombreCompleto,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    const SizedBox(height: 5),
                    Text(
                      '${employee.tipoDocumentoNombre ?? 'Documento'} · ${employee.numeroDocumento}',
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                    const SizedBox(height: 7),
                    Row(
                      children: [
                        const Icon(Icons.work_outline, size: 15),
                        const SizedBox(width: 4),
                        Expanded(
                          child: Text(
                            employee.cargoNombre ?? 'Sin cargo',
                            overflow: TextOverflow.ellipsis,
                            style: Theme.of(context).textTheme.bodySmall,
                          ),
                        ),
                        const SizedBox(width: 8),
                        Text(
                          DateFormat('dd/MM/yyyy').format(employee.fechaInicio),
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 10),
              Column(
                children: [
                  Container(
                    padding: const EdgeInsets.symmetric(
                      horizontal: 9,
                      vertical: 6,
                    ),
                    decoration: BoxDecoration(
                      color: employee.activo
                          ? Colors.green.shade50
                          : Colors.red.shade50,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Text(
                      employee.activo ? 'Activo' : 'Inactivo',
                      style: TextStyle(
                        color: statusColor,
                        fontSize: 11,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                  ),
                  const SizedBox(height: 8),
                  const Icon(Icons.chevron_right),
                ],
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _EmployeeError extends StatelessWidget {
  const _EmployeeError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return SizedBox(
      height: 320,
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
