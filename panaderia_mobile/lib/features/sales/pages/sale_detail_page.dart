// lib/features/sales/pages/sale_detail_page.dart
import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../viewmodels/sale_detail_view_model.dart';

class SaleDetailPage extends StatefulWidget {
  const SaleDetailPage({super.key, required this.saleId});

  final int saleId;

  @override
  State<SaleDetailPage> createState() => _SaleDetailPageState();
}

class _SaleDetailPageState extends State<SaleDetailPage> {
  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<SaleDetailViewModel>().load(widget.saleId);
    });
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<SaleDetailViewModel>();
    final sale = viewModel.sale;

    return Scaffold(
      appBar: AppBar(title: Text('Venta #${widget.saleId}')),
      body: viewModel.loading
          ? const LoadingView(message: 'Cargando venta...')
          : viewModel.error != null
              ? EmptyState(title: 'No se pudo cargar', message: viewModel.error, icon: Icons.error_outline)
              : sale == null
                  ? const EmptyState(title: 'Venta no encontrada')
                  : ListView(
                      padding: const EdgeInsets.all(16),
                      children: [
                        Card(
                          child: Padding(
                            padding: const EdgeInsets.all(16),
                            child: Column(
                              crossAxisAlignment: CrossAxisAlignment.start,
                              children: [
                                Text('Cliente: ${sale.clienteNombre ?? "Sin cliente"}'),
                                Text('Método de pago: ${sale.metodoPagoNombre ?? "-"}'),
                                Text('Estado: ${sale.estado ?? "-"}'),
                                const SizedBox(height: 8),
                                Text(
                                  'Total: S/ ${sale.montoTotal.toStringAsFixed(2)}',
                                  style: const TextStyle(fontWeight: FontWeight.w900, fontSize: 18),
                                ),
                              ],
                            ),
                          ),
                        ),
                        const SizedBox(height: 16),
                        Text('Productos', style: Theme.of(context).textTheme.titleMedium),
                        const SizedBox(height: 8),
                        if (viewModel.details.isEmpty)
                          const EmptyState(title: 'Sin líneas', message: 'Esta venta no tiene detalle.')
                        else
                          ...viewModel.details.map((detail) => Card(
                                margin: const EdgeInsets.only(bottom: 8),
                                child: ListTile(
                                  title: Text(detail.productoNombre),
                                  subtitle: Text('${detail.cantidad} x S/ ${detail.precioUnitario.toStringAsFixed(2)}'),
                                  trailing: Text('S/ ${detail.subtotal.toStringAsFixed(2)}'),
                                ),
                              )),
                      ],
                    ),
    );
  }
}
