import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../../core/session/cash_session_store.dart';
import '../../products/models/product.dart';
import '../../products/viewmodels/product_list_view_model.dart';
import '../models/payment_method.dart';
import '../models/product_price.dart';
import '../models/voucher_type.dart';
import '../repositories/sale_repository.dart';
import '../viewmodels/quick_sale_view_model.dart';

class QuickSalePage extends StatefulWidget {
  const QuickSalePage({super.key});

  @override
  State<QuickSalePage> createState() => _QuickSalePageState();
}

class _QuickSalePageState extends State<QuickSalePage> {
  final _trabajadorController = TextEditingController();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<QuickSaleViewModel>().loadCatalogs();
    });
  }

  @override
  void dispose() {
    _trabajadorController.dispose();
    super.dispose();
  }

  Future<void> _pickProduct(Product product) async {
    // Cargar precios del producto desde la API
    List<ProductPrice> prices = [];
    try {
      prices = await context.read<SaleRepository>().getProductPrices(
        product.productoId,
      );
    } catch (_) {
      // Si falla, el usuario puede escribir el precio manualmente
    }

    final defaultPrice = prices.isNotEmpty ? prices.first.precio : 0.0;
    final cantidadController = TextEditingController(text: '1');
    final precioController = TextEditingController(
      text: defaultPrice > 0 ? defaultPrice.toStringAsFixed(2) : '',
    );

    if (!mounted) return;

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: Text(product.nombre),
        content: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            if (prices.isNotEmpty) ...[
              // Chips con los precios disponibles
              Wrap(
                spacing: 8,
                children: prices
                    .map(
                      (price) => ActionChip(
                        label: Text(
                          '${price.nombrePrecio}: S/ ${price.precio.toStringAsFixed(2)}',
                        ),
                        onPressed: () {
                          precioController.text = price.precio.toStringAsFixed(
                            2,
                          );
                        },
                      ),
                    )
                    .toList(),
              ),
              const SizedBox(height: 12),
            ],
            TextField(
              controller: cantidadController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(labelText: 'Cantidad'),
            ),
            const SizedBox(height: 8),
            TextField(
              controller: precioController,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
              ),
              decoration: InputDecoration(
                labelText: 'Precio unitario (S/)',
                helperText: prices.isNotEmpty
                    ? 'Precio precargado del sistema'
                    : null,
              ),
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
            child: const Text('Agregar'),
          ),
        ],
      ),
    );

    if (confirmed != true) return;

    final cantidad = int.tryParse(cantidadController.text) ?? 0;
    final precio = double.tryParse(precioController.text) ?? 0;
    if (cantidad <= 0 || precio <= 0) return;

    if (mounted) {
      context.read<QuickSaleViewModel>().addProduct(product, cantidad, precio);
    }
  }

  Future<void> _submit() async {
    final trabajadorId = int.tryParse(_trabajadorController.text);

    if (trabajadorId == null) {
      ScaffoldMessenger.of(context).showSnackBar(
        const SnackBar(content: Text('Ingresa el ID de trabajador.')),
      );
      return;
    }

    final viewModel = context.read<QuickSaleViewModel>();
    final sale = await viewModel.submit(
      trabajadorId: trabajadorId,
      sesionCajaId: context.read<CashSessionStore>().sessionId,
    );

    if (!mounted) return;

    if (sale != null) {
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(
          content: Text('Venta #${sale.ventaId} registrada correctamente.'),
        ),
      );
      context.pop();
    } else if (viewModel.error != null) {
      ScaffoldMessenger.of(
        context,
      ).showSnackBar(SnackBar(content: Text(viewModel.error!)));
    }
  }

  @override
  Widget build(BuildContext context) {
    final products = context.watch<ProductListViewModel>();
    final quickSale = context.watch<QuickSaleViewModel>();

    return Scaffold(
      appBar: AppBar(title: const Text('Venta rápida')),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Text('Productos', style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 8),
          if (products.loading)
            const SizedBox(
              height: 160,
              child: LoadingView(message: 'Cargando productos...'),
            )
          else if (products.products.isEmpty)
            const EmptyState(
              title: 'Sin productos',
              message: 'No hay productos disponibles.',
            )
          else
            SizedBox(
              height: 180,
              child: ListView.separated(
                scrollDirection: Axis.horizontal,
                itemCount: products.products.length,
                separatorBuilder: (_, __) => const SizedBox(width: 8),
                itemBuilder: (context, index) {
                  final product = products.products[index];
                  return SizedBox(
                    width: 140,
                    child: Card(
                      child: InkWell(
                        onTap: () => _pickProduct(product),
                        child: Padding(
                          padding: const EdgeInsets.all(12),
                          child: Column(
                            mainAxisAlignment: MainAxisAlignment.center,
                            children: [
                              const Icon(
                                Icons.bakery_dining_outlined,
                                size: 32,
                              ),
                              const SizedBox(height: 8),
                              Text(
                                product.nombre,
                                textAlign: TextAlign.center,
                                maxLines: 2,
                                overflow: TextOverflow.ellipsis,
                              ),
                            ],
                          ),
                        ),
                      ),
                    ),
                  );
                },
              ),
            ),
          const Divider(height: 32),
          Text('Carrito', style: Theme.of(context).textTheme.titleMedium),
          const SizedBox(height: 8),
          if (quickSale.cart.isEmpty)
            const EmptyState(
              title: 'Carrito vacío',
              message: 'Toca un producto para agregarlo.',
            )
          else
            ...quickSale.cart.map(
              (item) => Card(
                margin: const EdgeInsets.only(bottom: 8),
                child: ListTile(
                  title: Text(item.productoNombre),
                  subtitle: Text(
                    '${item.cantidad} x S/ ${item.precioUnitario.toStringAsFixed(2)}',
                  ),
                  trailing: IconButton(
                    icon: const Icon(Icons.delete_outline),
                    onPressed: () => context
                        .read<QuickSaleViewModel>()
                        .removeProduct(item.productoId),
                  ),
                ),
              ),
            ),
          const SizedBox(height: 8),
          Text(
            'Total: S/ ${quickSale.total.toStringAsFixed(2)}',
            style: const TextStyle(fontWeight: FontWeight.w900, fontSize: 18),
          ),
          const Divider(height: 32),
          Text(
            'Datos de la venta',
            style: Theme.of(context).textTheme.titleMedium,
          ),
          const SizedBox(height: 8),
          if (quickSale.loadingCatalogs)
            const SizedBox(
              height: 100,
              child: LoadingView(message: 'Cargando catálogos...'),
            )
          else ...[
            DropdownButtonFormField<PaymentMethod>(
              initialValue: quickSale.selectedPaymentMethod,
              decoration: const InputDecoration(
                labelText: 'Método de pago',
                prefixIcon: Icon(Icons.payments_outlined),
              ),
              items: quickSale.paymentMethods
                  .map(
                    (method) => DropdownMenuItem(
                      value: method,
                      child: Text(method.nombre),
                    ),
                  )
                  .toList(),
              onChanged: (value) {
                if (value != null) quickSale.selectPaymentMethod(value);
              },
            ),
            const SizedBox(height: 12),
            DropdownButtonFormField<VoucherType>(
              initialValue: quickSale.selectedVoucherType,
              decoration: const InputDecoration(
                labelText: 'Tipo de comprobante',
                prefixIcon: Icon(Icons.receipt_outlined),
              ),
              items: quickSale.voucherTypes
                  .map(
                    (type) =>
                        DropdownMenuItem(value: type, child: Text(type.nombre)),
                  )
                  .toList(),
              onChanged: (value) {
                if (value != null) quickSale.selectVoucherType(value);
              },
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _trabajadorController,
              keyboardType: TextInputType.number,
              decoration: const InputDecoration(
                labelText: 'ID trabajador',
                prefixIcon: Icon(Icons.badge_outlined),
              ),
            ),
          ],
          const SizedBox(height: 16),
          if (quickSale.error != null) ...[
            Text(quickSale.error!, style: const TextStyle(color: Colors.red)),
            const SizedBox(height: 8),
          ],
          AppButton(
            label: 'Registrar venta',
            icon: Icons.check,
            loading: quickSale.submitting,
            onPressed: _submit,
          ),
        ],
      ),
    );
  }
}
