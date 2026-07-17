import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/app_text_field.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../viewmodels/product_stock_view_model.dart';

class ProductStockPage extends StatefulWidget {
  const ProductStockPage({super.key, required this.productId});

  final int productId;

  @override
  State<ProductStockPage> createState() => _ProductStockPageState();
}

class _ProductStockPageState extends State<ProductStockPage> {
  final _formKey = GlobalKey<FormState>();
  final _stockController = TextEditingController();
  bool _populated = false;

  @override
  void dispose() {
    _stockController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ProductStockViewModel>();
    if (!_populated && !viewModel.loading && viewModel.stock != null) {
      _stockController.text = '${viewModel.stock}';
      _populated = true;
    }

    return Scaffold(
      appBar: AppBar(title: const Text('Actualizar stock')),
      body: viewModel.loading
          ? const LoadingView(message: 'Consultando stock actual...')
          : viewModel.product == null
          ? _StockError(
              message: viewModel.error ?? 'Producto no encontrado.',
              onRetry: () => viewModel.load(widget.productId),
            )
          : SafeArea(
              child: SingleChildScrollView(
                padding: const EdgeInsets.all(16),
                child: Form(
                  key: _formKey,
                  autovalidateMode: AutovalidateMode.onUserInteraction,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Container(
                        width: double.infinity,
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
                            const Icon(
                              Icons.inventory_2_outlined,
                              color: Colors.white,
                              size: 34,
                            ),
                            const SizedBox(height: 14),
                            Text(
                              viewModel.product!.nombre,
                              style: const TextStyle(
                                color: Colors.white,
                                fontSize: 21,
                                fontWeight: FontWeight.w900,
                              ),
                            ),
                            const SizedBox(height: 4),
                            Text(
                              'Stock actual: ${viewModel.stock ?? 0} unidades',
                              style: const TextStyle(color: Colors.white70),
                            ),
                          ],
                        ),
                      ),
                      const SizedBox(height: 24),
                      Text(
                        'Nueva cantidad',
                        style: Theme.of(context).textTheme.titleLarge?.copyWith(
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Text(
                        'Se reemplazará el stock actual por el valor ingresado.',
                        style: Theme.of(context).textTheme.bodyMedium,
                      ),
                      const SizedBox(height: 16),
                      AppTextField(
                        controller: _stockController,
                        label: 'Stock *',
                        icon: Icons.numbers,
                        keyboardType: TextInputType.number,
                        inputFormatters: [
                          FilteringTextInputFormatter.digitsOnly,
                        ],
                        validator: (value) {
                          final stock = int.tryParse(value ?? '');
                          if (stock == null) {
                            return 'Ingresa una cantidad válida.';
                          }
                          if (stock < 0) {
                            return 'El stock no puede ser negativo.';
                          }
                          return null;
                        },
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
                      const SizedBox(height: 24),
                      AppButton(
                        label: 'Actualizar stock',
                        icon: Icons.sync,
                        loading: viewModel.saving,
                        onPressed: viewModel.saving
                            ? null
                            : () => _submit(viewModel),
                      ),
                    ],
                  ),
                ),
              ),
            ),
    );
  }

  Future<void> _submit(ProductStockViewModel viewModel) async {
    if (!_formKey.currentState!.validate()) return;
    final saved = await viewModel.updateStock(int.parse(_stockController.text));
    if (!mounted) return;
    if (!saved) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo actualizar el stock.',
      );
      return;
    }
    AppFeedback.showSuccess(context, 'Stock actualizado correctamente.');
    context.pop(true);
  }
}

class _StockError extends StatelessWidget {
  const _StockError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        EmptyState(
          title: 'No se pudo consultar el stock',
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
