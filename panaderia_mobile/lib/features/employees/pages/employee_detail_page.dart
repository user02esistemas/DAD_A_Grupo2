import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../models/employee.dart';
import '../viewmodels/employee_detail_view_model.dart';

class EmployeeDetailPage extends StatelessWidget {
  const EmployeeDetailPage({super.key, required this.employeeId});

  final int employeeId;

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<EmployeeDetailViewModel>();
    final employee = viewModel.employee;
    final permissions = context.read<PermissionService>();
    final canEdit = permissions.has('trabajadores.editar');
    final canDeactivate = permissions.has('trabajadores.desactivar');
    final canActivate = permissions.has('trabajadores.activar');

    return Scaffold(
      appBar: AppBar(
        title: const Text('Detalle del trabajador'),
        actions: [
          if (employee != null && employee.activo && canEdit)
            IconButton(
              tooltip: 'Editar trabajador',
              onPressed: () => _edit(context, viewModel, employee),
              icon: const Icon(Icons.edit_outlined),
            ),
        ],
      ),
      body: viewModel.loading
          ? const LoadingView(message: 'Consultando trabajador...')
          : viewModel.error != null && employee == null
          ? _DetailError(
              message: viewModel.error!,
              onRetry: () => viewModel.load(employeeId),
            )
          : employee == null
          ? const EmptyState(
              title: 'Trabajador no encontrado',
              icon: Icons.badge_outlined,
            )
          : RefreshIndicator(
              onRefresh: () => viewModel.load(employeeId),
              child: ListView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
                children: [
                  _EmployeeHero(employee: employee),
                  const SizedBox(height: 18),
                  _DetailSection(
                    title: 'Datos personales',
                    icon: Icons.person_outline,
                    children: [
                      _DetailRow(label: 'Nombres', value: employee.nombre),
                      _DetailRow(label: 'Apellidos', value: employee.apellido),
                      _DetailRow(
                        label: employee.tipoDocumentoNombre ?? 'Documento',
                        value: employee.numeroDocumento,
                      ),
                      _DetailRow(
                        label: 'Fecha de nacimiento',
                        value: _date(employee.fechaNacimiento),
                      ),
                      _DetailRow(
                        label: 'Correo electrónico',
                        value: _optional(employee.email),
                      ),
                      _DetailRow(
                        label: 'Teléfono',
                        value: _optional(employee.telefono),
                      ),
                      _DetailRow(
                        label: 'Dirección',
                        value: _optional(employee.direccion),
                        last: true,
                      ),
                    ],
                  ),
                  const SizedBox(height: 16),
                  _DetailSection(
                    title: 'Datos laborales',
                    icon: Icons.work_outline,
                    children: [
                      _DetailRow(
                        label: 'Cargo',
                        value: employee.cargoNombre ?? 'Sin cargo',
                      ),
                      _DetailRow(
                        label: 'Fecha de inicio',
                        value: _date(employee.fechaInicio),
                      ),
                      _DetailRow(
                        label: 'Fecha de finalización',
                        value: employee.fechaFin == null
                            ? 'Relación vigente'
                            : _date(employee.fechaFin!),
                      ),
                      _DetailRow(
                        label: 'Salario',
                        value: NumberFormat.currency(
                          locale: 'es_PE',
                          symbol: 'S/ ',
                        ).format(employee.salario),
                      ),
                      _DetailRow(
                        label: 'Estado',
                        value: employee.activo ? 'Activo' : 'Inactivo',
                        last: true,
                      ),
                    ],
                  ),
                  if (viewModel.error != null) ...[
                    const SizedBox(height: 14),
                    Text(
                      viewModel.error!,
                      style: TextStyle(
                        color: Colors.red.shade700,
                        fontWeight: FontWeight.w700,
                      ),
                    ),
                  ],
                  if ((employee.activo && (canEdit || canDeactivate)) ||
                      (!employee.activo && canActivate)) ...[
                    const SizedBox(height: 18),
                    _ActionCard(
                      employee: employee,
                      loading: viewModel.changingStatus,
                      canEdit: canEdit,
                      canDeactivate: canDeactivate,
                      canActivate: canActivate,
                      onEdit: () => _edit(context, viewModel, employee),
                      onChangeStatus: () => _confirmStatus(
                        context,
                        viewModel,
                        employee,
                        activate: !employee.activo,
                      ),
                    ),
                  ],
                ],
              ),
            ),
    );
  }

  Future<void> _edit(
    BuildContext context,
    EmployeeDetailViewModel viewModel,
    Employee employee,
  ) async {
    final changed = await context.push<bool>(
      '/employees/${employee.trabajadorId}/edit',
    );
    if (changed == true && context.mounted) {
      await viewModel.load(employee.trabajadorId);
    }
  }

  Future<void> _confirmStatus(
    BuildContext context,
    EmployeeDetailViewModel viewModel,
    Employee employee, {
    required bool activate,
  }) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        icon: Icon(
          activate ? Icons.person_add_alt_1 : Icons.person_off_outlined,
        ),
        title: Text(activate ? 'Activar trabajador' : 'Desactivar trabajador'),
        content: Text(
          activate
              ? '¿Deseas activar nuevamente a ${employee.nombreCompleto}? Volverá a aparecer entre los trabajadores activos.'
              : '¿Deseas desactivar a ${employee.nombreCompleto}? Esta es una baja lógica y conservará su historial.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: Text(activate ? 'Activar' : 'Desactivar'),
          ),
        ],
      ),
    );
    if (confirmed != true || !context.mounted) return;

    final changed = await viewModel.changeStatus(activate: activate);
    if (!context.mounted) return;
    if (!changed) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo actualizar el estado.',
      );
      return;
    }
    AppFeedback.showSuccess(
      context,
      activate
          ? 'Trabajador activado correctamente.'
          : 'Trabajador desactivado correctamente.',
    );
  }

  static String _date(DateTime value) {
    return DateFormat('dd/MM/yyyy').format(value);
  }

  static String _optional(String? value) {
    return value?.trim().isNotEmpty == true ? value! : 'No registrado';
  }
}

class _EmployeeHero extends StatelessWidget {
  const _EmployeeHero({required this.employee});

  final Employee employee;

  @override
  Widget build(BuildContext context) {
    final activeColor = employee.activo
        ? Colors.green.shade700
        : Colors.red.shade700;
    return Container(
      padding: const EdgeInsets.all(22),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [
            Theme.of(context).colorScheme.primary,
            const Color(0xFF92400E),
          ],
        ),
        borderRadius: BorderRadius.circular(24),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          const Icon(Icons.badge_outlined, color: Colors.white, size: 38),
          const SizedBox(height: 14),
          Text(
            employee.nombreCompleto,
            style: const TextStyle(
              color: Colors.white,
              fontSize: 22,
              fontWeight: FontWeight.w900,
            ),
          ),
          const SizedBox(height: 5),
          Text(
            employee.cargoNombre ?? 'Sin cargo',
            style: const TextStyle(color: Colors.white70),
          ),
          const SizedBox(height: 14),
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 11, vertical: 7),
            decoration: BoxDecoration(
              color: Colors.white,
              borderRadius: BorderRadius.circular(13),
            ),
            child: Text(
              employee.activo ? 'Trabajador activo' : 'Trabajador inactivo',
              style: TextStyle(color: activeColor, fontWeight: FontWeight.w900),
            ),
          ),
        ],
      ),
    );
  }
}

class _DetailSection extends StatelessWidget {
  const _DetailSection({
    required this.title,
    required this.icon,
    required this.children,
  });

  final String title;
  final IconData icon;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.all(18),
        child: Column(
          children: [
            Row(
              children: [
                Icon(icon, color: Theme.of(context).colorScheme.primary),
                const SizedBox(width: 10),
                Text(
                  title,
                  style: Theme.of(context).textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 14),
            ...children,
          ],
        ),
      ),
    );
  }
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({
    required this.label,
    required this.value,
    this.last = false,
  });

  final String label;
  final String value;
  final bool last;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.symmetric(vertical: 10),
      decoration: BoxDecoration(
        border: last
            ? null
            : Border(
                bottom: BorderSide(
                  color: Theme.of(context).colorScheme.outlineVariant,
                ),
              ),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(label, style: Theme.of(context).textTheme.bodySmall),
          const SizedBox(height: 3),
          Text(value, style: const TextStyle(fontWeight: FontWeight.w800)),
        ],
      ),
    );
  }
}

class _ActionCard extends StatelessWidget {
  const _ActionCard({
    required this.employee,
    required this.loading,
    required this.canEdit,
    required this.canDeactivate,
    required this.canActivate,
    required this.onEdit,
    required this.onChangeStatus,
  });

  final Employee employee;
  final bool loading;
  final bool canEdit;
  final bool canDeactivate;
  final bool canActivate;
  final VoidCallback onEdit;
  final VoidCallback onChangeStatus;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Row(
          children: [
            if (employee.activo && canEdit)
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: loading ? null : onEdit,
                  icon: const Icon(Icons.edit_outlined),
                  label: const Text('Editar'),
                ),
              ),
            if (employee.activo && canEdit && canDeactivate)
              const SizedBox(width: 10),
            if ((employee.activo && canDeactivate) ||
                (!employee.activo && canActivate))
              Expanded(
                child: FilledButton.tonalIcon(
                  onPressed: loading ? null : onChangeStatus,
                  icon: loading
                      ? const SizedBox(
                          height: 18,
                          width: 18,
                          child: CircularProgressIndicator(strokeWidth: 2),
                        )
                      : Icon(
                          employee.activo
                              ? Icons.person_off_outlined
                              : Icons.person_add_alt_1,
                        ),
                  label: Text(employee.activo ? 'Desactivar' : 'Activar'),
                ),
              ),
          ],
        ),
      ),
    );
  }
}

class _DetailError extends StatelessWidget {
  const _DetailError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        EmptyState(
          title: 'No se pudo cargar el trabajador',
          message: message,
          icon: Icons.cloud_off_outlined,
        ),
        FilledButton.icon(
          onPressed: onRetry,
          icon: const Icon(Icons.refresh),
          label: const Text('Reintentar'),
        ),
      ],
    );
  }
}
