import 'package:flutter/material.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/cash_box.dart';
import '../viewmodels/cash_view_model.dart';

class CashPage extends StatefulWidget {
  const CashPage({super.key});

  @override
  State<CashPage> createState() => _CashPageState();
}

class _CashPageState extends State<CashPage> {
  final _initialAmountController = TextEditingController(text: '0.00');
  final _openObservationController = TextEditingController();
  int? _selectedCashBoxId;

  @override
  void dispose() {
    _initialAmountController.dispose();
    _openObservationController.dispose();
    super.dispose();
  }

  Future<void> _openCash() async {
    final amount = double.tryParse(_initialAmountController.text) ?? -1;
    final success = await context.read<CashViewModel>().open(
      cashBoxId: _selectedCashBoxId ?? 0,
      initialAmount: amount,
      observation: _openObservationController.text,
    );
    if (!mounted) return;
    final viewModel = context.read<CashViewModel>();
    if (success) {
      AppFeedback.showSuccess(context, 'Caja abierta correctamente.');
      _initialAmountController.text = '0.00';
      _openObservationController.clear();
    } else if (viewModel.error != null) {
      AppFeedback.showError(context, viewModel.error!);
    }
  }

  Future<void> _showCloseDialog() async {
    final countedController = TextEditingController();
    final observationController = TextEditingController();
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Cerrar caja'),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            TextField(
              controller: countedController,
              autofocus: true,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
              ),
              decoration: const InputDecoration(
                labelText: 'Efectivo contado',
                prefixText: 'S/ ',
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: observationController,
              minLines: 2,
              maxLines: 3,
              decoration: const InputDecoration(labelText: 'Observacion'),
            ),
          ],
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            onPressed: () => Navigator.pop(dialogContext, true),
            child: const Text('Confirmar cierre'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;
    final amount = double.tryParse(countedController.text) ?? -1;
    final success = await context.read<CashViewModel>().close(
      countedAmount: amount,
      observation: observationController.text,
    );
    if (!mounted) return;
    final viewModel = context.read<CashViewModel>();
    if (success) {
      AppFeedback.showSuccess(context, 'Caja cerrada correctamente.');
    } else if (viewModel.error != null) {
      AppFeedback.showError(context, viewModel.error!);
    }
  }

  @override
  Widget build(BuildContext context) {
    final permissions = context.read<PermissionService>();
    final canOpen = permissions.has('caja.abrir');
    final canClose = permissions.has('caja.cerrar');

    return Scaffold(
      appBar: AppBar(
        title: const Text('Caja'),
        actions: [
          IconButton(
            tooltip: 'Actualizar',
            onPressed: () => context.read<CashViewModel>().loadStatus(),
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      drawer: const MainDrawer(currentRoute: '/cash'),
      body: Consumer<CashViewModel>(
        builder: (context, viewModel, _) {
          if (viewModel.loading) {
            return const LoadingView(message: 'Consultando caja...');
          }
          if (viewModel.error != null && viewModel.cashBoxes.isEmpty) {
            return _ErrorState(
              message: viewModel.error!,
              onRetry: viewModel.loadStatus,
            );
          }
          if (viewModel.hasOpenSession) {
            return _OpenCashView(
              viewModel: viewModel,
              canClose: canClose,
              onClose: _showCloseDialog,
            );
          }
          if (!canOpen) {
            return const EmptyState(
              title: 'Sin caja abierta',
              message: 'No tienes permiso para abrir una caja desde la app.',
            );
          }
          return _OpenCashForm(
            cashBoxes: viewModel.cashBoxes,
            selectedCashBoxId: _selectedCashBoxId,
            initialAmountController: _initialAmountController,
            observationController: _openObservationController,
            saving: viewModel.saving,
            onChanged: (cashBox) =>
                setState(() => _selectedCashBoxId = cashBox?.id),
            onSubmit: _openCash,
          );
        },
      ),
    );
  }
}

class _OpenCashForm extends StatelessWidget {
  const _OpenCashForm({
    required this.cashBoxes,
    required this.selectedCashBoxId,
    required this.initialAmountController,
    required this.observationController,
    required this.saving,
    required this.onChanged,
    required this.onSubmit,
  });

  final List<CashBox> cashBoxes;
  final int? selectedCashBoxId;
  final TextEditingController initialAmountController;
  final TextEditingController observationController;
  final bool saving;
  final ValueChanged<CashBox?> onChanged;
  final VoidCallback onSubmit;

  @override
  Widget build(BuildContext context) {
    if (cashBoxes.isEmpty) {
      return const EmptyState(
        title: 'Sin cajas disponibles',
        message: 'No hay cajas activas configuradas para abrir.',
      );
    }
    return ListView(
      padding: const EdgeInsets.all(20),
      children: [
        _SectionHeader(
          icon: Icons.lock_open_rounded,
          title: 'Iniciar turno',
          subtitle: 'Registra el saldo físico con el que comienza la caja.',
        ),
        const SizedBox(height: 20),
        Card(
          child: Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              children: [
                DropdownButtonFormField<int>(
                  initialValue: selectedCashBoxId,
                  decoration: const InputDecoration(
                    labelText: 'Caja disponible',
                    prefixIcon: Icon(Icons.point_of_sale_outlined),
                  ),
                  items: cashBoxes
                      .map(
                        (box) => DropdownMenuItem<int>(
                          value: box.id,
                          child: Text(box.name),
                        ),
                      )
                      .toList(),
                  onChanged: (id) {
                    CashBox? selected;
                    for (final cashBox in cashBoxes) {
                      if (cashBox.id == id) {
                        selected = cashBox;
                        break;
                      }
                    }
                    onChanged(selected);
                  },
                ),
                const SizedBox(height: 16),
                TextField(
                  controller: initialAmountController,
                  keyboardType: const TextInputType.numberWithOptions(
                    decimal: true,
                  ),
                  decoration: const InputDecoration(
                    labelText: 'Saldo inicial',
                    prefixText: 'S/ ',
                    prefixIcon: Icon(Icons.payments_outlined),
                  ),
                ),
                const SizedBox(height: 16),
                TextField(
                  controller: observationController,
                  minLines: 2,
                  maxLines: 3,
                  decoration: const InputDecoration(
                    labelText: 'Observacion',
                    prefixIcon: Icon(Icons.notes_outlined),
                  ),
                ),
                const SizedBox(height: 24),
                AppButton(
                  label: 'Abrir caja',
                  icon: Icons.lock_open_rounded,
                  loading: saving,
                  onPressed: onSubmit,
                ),
              ],
            ),
          ),
        ),
      ],
    );
  }
}

class _OpenCashView extends StatelessWidget {
  const _OpenCashView({
    required this.viewModel,
    required this.canClose,
    required this.onClose,
  });

  final CashViewModel viewModel;
  final bool canClose;
  final VoidCallback onClose;

  @override
  Widget build(BuildContext context) {
    final session = viewModel.openSession!;
    final summary = viewModel.summary;
    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
    return RefreshIndicator(
      onRefresh: viewModel.loadStatus,
      child: ListView(
        padding: const EdgeInsets.all(20),
        children: [
          Container(
            padding: const EdgeInsets.all(20),
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.primaryContainer,
              borderRadius: BorderRadius.circular(24),
            ),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: [
                    Icon(
                      Icons.lock_open_rounded,
                      color: Theme.of(context).colorScheme.onPrimaryContainer,
                    ),
                    const SizedBox(width: 8),
                    const Text(
                      'CAJA ABIERTA',
                      style: TextStyle(fontWeight: FontWeight.w900),
                    ),
                    const Spacer(),
                    const Icon(Icons.circle, size: 10, color: Colors.green),
                  ],
                ),
                const SizedBox(height: 16),
                Text(
                  session.cashBoxName,
                  style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 4),
                Text('Sesion #${session.id}'),
                const SizedBox(height: 20),
                Text(
                  'Efectivo esperado',
                  style: Theme.of(context).textTheme.labelLarge,
                ),
                Text(
                  currency.format(
                    summary?.expectedAmount ?? session.initialAmount,
                  ),
                  style: Theme.of(context).textTheme.displaySmall?.copyWith(
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
          ),
          const SizedBox(height: 20),
          Text(
            'Resumen del turno',
            style: Theme.of(
              context,
            ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
          ),
          const SizedBox(height: 12),
          GridView.count(
            crossAxisCount: 2,
            shrinkWrap: true,
            physics: const NeverScrollableScrollPhysics(),
            mainAxisSpacing: 12,
            crossAxisSpacing: 12,
            childAspectRatio: 1.55,
            children: [
              _SummaryTile(
                label: 'Saldo inicial',
                value: currency.format(
                  summary?.initialAmount ?? session.initialAmount,
                ),
                icon: Icons.account_balance_wallet_outlined,
              ),
              _SummaryTile(
                label: 'Ventas',
                value: currency.format(summary?.salesTotal ?? 0),
                icon: Icons.trending_up_rounded,
              ),
              _SummaryTile(
                label: 'Ingresos',
                value: currency.format(summary?.incomeTotal ?? 0),
                icon: Icons.add_circle_outline,
              ),
              _SummaryTile(
                label: 'Salidas',
                value: currency.format(summary?.totalOutflows ?? 0),
                icon: Icons.remove_circle_outline,
              ),
            ],
          ),
          const SizedBox(height: 24),
          if (canClose)
            AppButton(
              label: 'Cerrar caja',
              icon: Icons.lock_outline,
              loading: viewModel.saving,
              onPressed: onClose,
            )
          else
            const _PermissionHint(),
        ],
      ),
    );
  }
}

class _SummaryTile extends StatelessWidget {
  const _SummaryTile({
    required this.label,
    required this.value,
    required this.icon,
  });
  final String label;
  final String value;
  final IconData icon;

  @override
  Widget build(BuildContext context) => Card(
    margin: EdgeInsets.zero,
    child: Padding(
      padding: const EdgeInsets.all(14),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          Icon(icon, size: 18, color: Theme.of(context).colorScheme.primary),
          const SizedBox(height: 8),
          Text(label, style: Theme.of(context).textTheme.labelSmall),
          Text(value, style: const TextStyle(fontWeight: FontWeight.w900)),
        ],
      ),
    ),
  );
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader({
    required this.icon,
    required this.title,
    required this.subtitle,
  });
  final IconData icon;
  final String title;
  final String subtitle;

  @override
  Widget build(BuildContext context) => Row(
    children: [
      CircleAvatar(child: Icon(icon)),
      const SizedBox(width: 12),
      Expanded(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              title,
              style: Theme.of(
                context,
              ).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w900),
            ),
            const SizedBox(height: 2),
            Text(subtitle),
          ],
        ),
      ),
    ],
  );
}

class _ErrorState extends StatelessWidget {
  const _ErrorState({required this.message, required this.onRetry});
  final String message;
  final Future<void> Function() onRetry;

  @override
  Widget build(BuildContext context) => Center(
    child: Padding(
      padding: const EdgeInsets.all(24),
      child: Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          const Icon(Icons.error_outline, size: 42),
          const SizedBox(height: 12),
          Text(message, textAlign: TextAlign.center),
          const SizedBox(height: 12),
          OutlinedButton.icon(
            onPressed: onRetry,
            icon: const Icon(Icons.refresh),
            label: const Text('Reintentar'),
          ),
        ],
      ),
    ),
  );
}

class _PermissionHint extends StatelessWidget {
  const _PermissionHint();

  @override
  Widget build(BuildContext context) => const Card(
    child: Padding(
      padding: EdgeInsets.all(16),
      child: Row(
        children: [
          Icon(Icons.info_outline),
          SizedBox(width: 12),
          Expanded(child: Text('No tienes permiso para cerrar esta caja.')),
        ],
      ),
    ),
  );
}
