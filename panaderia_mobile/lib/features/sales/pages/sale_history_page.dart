// lib/features/sales/pages/sale_history_page.dart
import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/sale.dart';
import '../viewmodels/sale_history_view_model.dart';

class SaleHistoryPage extends StatefulWidget {
  const SaleHistoryPage({super.key});

  @override
  State<SaleHistoryPage> createState() => _SaleHistoryPageState();
}

class _SaleHistoryPageState extends State<SaleHistoryPage> {
  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<SaleHistoryViewModel>();

    return Scaffold(
      appBar: AppBar(title: const Text('Historial de ventas')),
      drawer: const MainDrawer(currentRoute: '/sales/history'),
      floatingActionButton: FloatingActionButton.extended(
        onPressed: () => context.push('/sales/new'),
        icon: const Icon(Icons.add),
        label: const Text('Venta rápida'),
      ),
      body: RefreshIndicator(
        onRefresh: () => viewModel.loadSales(),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            if (viewModel.loading)
              const SizedBox(height: 360, child: LoadingView(message: 'Cargando ventas...'))
            else if (viewModel.error != null)
              EmptyState(title: 'No se pudo cargar', message: viewModel.error, icon: Icons.error_outline)
            else if (viewModel.sales.isEmpty)
              const EmptyState(title: 'Sin ventas', message: 'No hay ventas registradas todavía.')
            else
              ...viewModel.sales.map((sale) => _SaleCard(sale: sale)),
          ],
        ),
      ),
    );
  }
}

class _SaleCard extends StatelessWidget {
  const _SaleCard({required this.sale});

  final Sale sale;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: const CircleAvatar(child: Icon(Icons.receipt_long_outlined)),
        title: Text('Venta #${sale.ventaId}', style: const TextStyle(fontWeight: FontWeight.w900)),
        subtitle: Text([
          sale.clienteNombre,
          sale.metodoPagoNombre,
          sale.estado,
        ].where((value) => value != null && value.trim().isNotEmpty).join(' · ')),
        trailing: Text('S/ ${sale.montoTotal.toStringAsFixed(2)}', style: const TextStyle(fontWeight: FontWeight.w900)),
        onTap: () => context.push('/sales/${sale.ventaId}'),
      ),
    );
  }
}
