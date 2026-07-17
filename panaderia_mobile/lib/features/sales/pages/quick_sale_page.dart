import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/session/cash_session_store.dart';
import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../products/models/product.dart';
import '../../products/viewmodels/product_list_view_model.dart';
import '../models/payment_method.dart';
import '../models/product_price.dart';
import '../models/sale_detail.dart';
import '../models/voucher_type.dart';
import '../repositories/sale_repository.dart';
import '../viewmodels/quick_sale_view_model.dart';

class QuickSalePage extends StatefulWidget {
  const QuickSalePage({super.key});

  @override
  State<QuickSalePage> createState() => _QuickSalePageState();
}

class _QuickSalePageState extends State<QuickSalePage> {
  final _searchController = TextEditingController();

  @override
  void initState() {
    super.initState();
    WidgetsBinding.instance.addPostFrameCallback((_) {
      context.read<QuickSaleViewModel>().loadCatalogs();
    });
  }

  @override
  void dispose() {
    _searchController.dispose();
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

    final defaultPrice = prices.isNotEmpty
        ? prices.first.precio
        : product.primaryPrice?.precio ?? 0.0;

    if (!mounted) return;

    final selection = await showDialog<_ProductSelection>(
      context: context,
      builder: (_) => _ProductSelectionDialog(
        product: product,
        prices: prices,
        defaultPrice: defaultPrice,
      ),
    );

    if (selection == null || !mounted) return;

    context.read<QuickSaleViewModel>().addProduct(
      product,
      selection.cantidad,
      selection.precio,
    );
  }

  List<Product> _filterProducts(List<Product> products) {
    final query = _searchController.text.trim().toLowerCase();
    if (query.isEmpty) return products;
    return products.where((product) {
      final searchable = [
        product.nombre,
        product.categoriaNombre,
        product.descripcion,
      ].whereType<String>().join(' ').toLowerCase();
      return searchable.contains(query);
    }).toList();
  }

  Future<void> _submit(
    QuickSaleViewModel viewModel,
    CashSessionStore cashSession,
  ) async {
    if (viewModel.cart.isEmpty) {
      AppFeedback.showError(
        context,
        'Agrega productos antes de registrar la venta.',
      );
      return;
    }

    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        title: const Text('Confirmar venta'),
        content: Text(
          'Registrar ${viewModel.cart.length} producto(s) por '
          'S/ ${viewModel.total.toStringAsFixed(2)}.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.pop(dialogContext, false),
            child: const Text('Revisar'),
          ),
          FilledButton.icon(
            onPressed: () => Navigator.pop(dialogContext, true),
            icon: const Icon(Icons.check_circle_outline),
            label: const Text('Registrar'),
          ),
        ],
      ),
    );
    if (confirmed != true || !mounted) return;

    final sale = await viewModel.submit(sesionCajaId: cashSession.sessionId);

    if (!mounted) return;

    if (sale != null) {
      AppFeedback.showSuccess(
        context,
        'Venta #${sale.ventaId} registrada correctamente.',
      );
      context.pop();
    } else if (viewModel.error != null) {
      AppFeedback.showError(context, viewModel.error!);
    }
  }

  @override
  Widget build(BuildContext context) {
    final products = context.watch<ProductListViewModel>();
    final quickSale = context.watch<QuickSaleViewModel>();
    final cashSession = context.watch<CashSessionStore>();
    final filteredProducts = _filterProducts(products.products);

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Venta rápida'),
            Text(
              'Punto de venta',
              style: TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
            ),
          ],
        ),
      ),
      bottomNavigationBar: _SaleTotalBar(
        total: quickSale.total,
        itemCount: quickSale.cart.length,
        submitting: quickSale.submitting,
        onSubmit: () => _submit(quickSale, cashSession),
      ),
      body: SafeArea(
        top: false,
        child: ListView(
          padding: const EdgeInsets.fromLTRB(16, 8, 16, 24),
          children: [
            _PosHeader(cashSession: cashSession),
            const SizedBox(height: 20),
            TextField(
              controller: _searchController,
              textInputAction: TextInputAction.search,
              onChanged: (_) => setState(() {}),
              decoration: InputDecoration(
                labelText: 'Buscar en el catálogo',
                hintText: 'Pan, pastel, categoría...',
                prefixIcon: const Icon(Icons.search),
                suffixIcon: _searchController.text.isEmpty
                    ? null
                    : IconButton(
                        tooltip: 'Limpiar búsqueda',
                        onPressed: () {
                          _searchController.clear();
                          setState(() {});
                        },
                        icon: const Icon(Icons.close),
                      ),
              ),
            ),
            const SizedBox(height: 20),
            _SectionHeading(
              title: 'Catálogo',
              subtitle: products.loading
                  ? 'Actualizando productos'
                  : '${filteredProducts.length} productos visibles',
              icon: Icons.bakery_dining_outlined,
            ),
            const SizedBox(height: 10),
            if (products.loading)
              const SizedBox(
                height: 220,
                child: LoadingView(message: 'Cargando productos...'),
              )
            else if (products.error != null)
              _LoadError(
                message: products.error!,
                onRetry: () => products.loadProducts(),
              )
            else if (products.products.isEmpty)
              const SizedBox(
                height: 220,
                child: EmptyState(
                  title: 'Sin productos disponibles',
                  message: 'Actualiza el catálogo e inténtalo nuevamente.',
                  icon: Icons.inventory_2_outlined,
                ),
              )
            else if (filteredProducts.isEmpty)
              const SizedBox(
                height: 180,
                child: EmptyState(
                  title: 'No hay coincidencias',
                  message: 'Prueba con otro nombre o categoría.',
                  icon: Icons.search_off_outlined,
                ),
              )
            else
              LayoutBuilder(
                builder: (context, constraints) {
                  final columns = constraints.maxWidth >= 560 ? 3 : 2;
                  return GridView.builder(
                    shrinkWrap: true,
                    physics: const NeverScrollableScrollPhysics(),
                    itemCount: filteredProducts.length,
                    gridDelegate: SliverGridDelegateWithFixedCrossAxisCount(
                      crossAxisCount: columns,
                      mainAxisSpacing: 10,
                      crossAxisSpacing: 10,
                      childAspectRatio: columns == 2 ? .83 : .96,
                    ),
                    itemBuilder: (context, index) => _ProductTile(
                      product: filteredProducts[index],
                      enabled: !quickSale.submitting,
                      onTap: () => _pickProduct(filteredProducts[index]),
                    ),
                  );
                },
              ),
            const SizedBox(height: 24),
            _SectionHeading(
              title: 'Carrito',
              subtitle: quickSale.cart.isEmpty
                  ? 'Aún no agregas productos'
                  : '${quickSale.cart.length} productos seleccionados',
              icon: Icons.shopping_cart_outlined,
            ),
            const SizedBox(height: 10),
            if (quickSale.cart.isEmpty)
              const EmptyState(
                title: 'Carrito vacío',
                message: 'Toca un producto del catálogo para agregarlo.',
                icon: Icons.remove_shopping_cart_outlined,
              )
            else
              ...quickSale.cart.map(
                (item) => _CartItem(
                  item: item,
                  enabled: !quickSale.submitting,
                  onIncrement: () =>
                      quickSale.incrementProduct(item.productoId),
                  onDecrement: () =>
                      quickSale.decrementProduct(item.productoId),
                  onRemove: () => quickSale.removeProduct(item.productoId),
                ),
              ),
            const SizedBox(height: 24),
            _SectionHeading(
              title: 'Cobro',
              subtitle: 'Define el pago y comprobante',
              icon: Icons.payments_outlined,
            ),
            const SizedBox(height: 10),
            if (quickSale.loadingCatalogs)
              const SizedBox(
                height: 160,
                child: LoadingView(message: 'Cargando opciones de cobro...'),
              )
            else if (quickSale.error != null &&
                (quickSale.paymentMethods.isEmpty ||
                    quickSale.voucherTypes.isEmpty))
              _LoadError(
                message: quickSale.error!,
                onRetry: quickSale.loadCatalogs,
              )
            else
              _PaymentSelectors(viewModel: quickSale),
          ],
        ),
      ),
    );
  }
}

class _ProductSelection {
  const _ProductSelection({required this.cantidad, required this.precio});

  final int cantidad;
  final double precio;
}

class _ProductSelectionDialog extends StatefulWidget {
  const _ProductSelectionDialog({
    required this.product,
    required this.prices,
    required this.defaultPrice,
  });

  final Product product;
  final List<ProductPrice> prices;
  final double defaultPrice;

  @override
  State<_ProductSelectionDialog> createState() =>
      _ProductSelectionDialogState();
}

class _ProductSelectionDialogState extends State<_ProductSelectionDialog> {
  late final TextEditingController _quantityController;
  late final TextEditingController _priceController;
  int? _selectedPriceId;
  String? _validationError;

  @override
  void initState() {
    super.initState();
    _selectedPriceId = widget.prices.isNotEmpty
        ? widget.prices.first.precioId
        : null;
    _quantityController = TextEditingController(text: '1');
    _priceController = TextEditingController(
      text: widget.defaultPrice > 0
          ? widget.defaultPrice.toStringAsFixed(2)
          : '',
    );
  }

  @override
  void dispose() {
    _quantityController.dispose();
    _priceController.dispose();
    super.dispose();
  }

  void _selectPrice(ProductPrice price) {
    setState(() {
      _selectedPriceId = price.precioId;
      _priceController.text = price.precio.toStringAsFixed(2);
    });
  }

  void _addToCart() {
    final quantity = int.tryParse(_quantityController.text) ?? 0;
    final price =
        double.tryParse(_priceController.text.replaceAll(',', '.')) ?? 0;
    if (quantity <= 0 || price <= 0) {
      setState(() {
        _validationError = 'Ingresa una cantidad y un precio mayores que cero.';
      });
      return;
    }
    Navigator.pop(
      context,
      _ProductSelection(cantidad: quantity, precio: price),
    );
  }

  @override
  Widget build(BuildContext context) {
    return AlertDialog(
      title: Text(widget.product.nombre),
      content: SingleChildScrollView(
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              widget.product.unitLabel,
              style: Theme.of(context).textTheme.bodySmall,
            ),
            if (widget.prices.isNotEmpty) ...[
              const SizedBox(height: 16),
              Text('Precio', style: Theme.of(context).textTheme.labelLarge),
              const SizedBox(height: 8),
              Wrap(
                spacing: 8,
                runSpacing: 8,
                children: widget.prices
                    .map(
                      (price) => FilterChip(
                        selected: _selectedPriceId == price.precioId,
                        label: Text(
                          '${price.nombrePrecio}  S/ ${price.precio.toStringAsFixed(2)}',
                        ),
                        onSelected: (_) => _selectPrice(price),
                      ),
                    )
                    .toList(),
              ),
            ],
            const SizedBox(height: 16),
            TextField(
              controller: _quantityController,
              autofocus: true,
              keyboardType: TextInputType.number,
              textInputAction: TextInputAction.next,
              decoration: const InputDecoration(
                labelText: 'Cantidad',
                prefixIcon: Icon(Icons.exposure_plus_1_outlined),
              ),
            ),
            const SizedBox(height: 12),
            TextField(
              controller: _priceController,
              keyboardType: const TextInputType.numberWithOptions(
                decimal: true,
              ),
              decoration: const InputDecoration(
                labelText: 'Precio unitario',
                prefixText: 'S/ ',
                prefixIcon: Icon(Icons.sell_outlined),
              ),
            ),
            if (_validationError != null) ...[
              const SizedBox(height: 10),
              Text(
                _validationError!,
                style: TextStyle(color: Theme.of(context).colorScheme.error),
              ),
            ],
          ],
        ),
      ),
      actions: [
        TextButton(
          onPressed: () => Navigator.pop(context),
          child: const Text('Cancelar'),
        ),
        FilledButton.icon(
          onPressed: _addToCart,
          icon: const Icon(Icons.add_shopping_cart_outlined),
          label: const Text('Agregar'),
        ),
      ],
    );
  }
}

class _PosHeader extends StatelessWidget {
  const _PosHeader({required this.cashSession});

  final CashSessionStore cashSession;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    final hasSession = cashSession.hasOpenSession;
    final sessionLabel = hasSession
        ? '${cashSession.cashBoxName ?? 'Caja activa'} · Sesión #${cashSession.sessionId}'
        : 'Sin sesión de caja abierta';

    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(24),
        gradient: LinearGradient(
          colors: [colors.primary, colors.primaryContainer],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
      ),
      child: Row(
        children: [
          Container(
            height: 54,
            width: 54,
            decoration: BoxDecoration(
              color: Colors.white.withValues(alpha: .16),
              borderRadius: BorderRadius.circular(18),
            ),
            child: const Icon(
              Icons.point_of_sale_outlined,
              color: Colors.white,
              size: 28,
            ),
          ),
          const SizedBox(width: 16),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                const Text(
                  'POS móvil',
                  style: TextStyle(
                    color: Colors.white70,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 4),
                Text(
                  hasSession
                      ? 'Caja lista para vender'
                      : 'Venta sin caja asociada',
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 5),
                Text(
                  sessionLabel,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(color: Colors.white70),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _SectionHeading extends StatelessWidget {
  const _SectionHeading({
    required this.title,
    required this.subtitle,
    required this.icon,
  });

  final String title;
  final String subtitle;
  final IconData icon;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Row(
      children: [
        Container(
          height: 38,
          width: 38,
          decoration: BoxDecoration(
            color: colors.primaryContainer,
            borderRadius: BorderRadius.circular(12),
          ),
          child: Icon(icon, color: colors.onPrimaryContainer, size: 20),
        ),
        const SizedBox(width: 10),
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
              ),
              Text(subtitle, style: Theme.of(context).textTheme.bodySmall),
            ],
          ),
        ),
      ],
    );
  }
}

class _ProductTile extends StatelessWidget {
  const _ProductTile({
    required this.product,
    required this.enabled,
    required this.onTap,
  });

  final Product product;
  final bool enabled;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    final price = product.primaryPrice;
    final stockColor = product.hasLowStock ? colors.error : colors.primary;

    return Card(
      margin: EdgeInsets.zero,
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: enabled ? onTap : null,
        child: Padding(
          padding: const EdgeInsets.all(14),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                children: [
                  Container(
                    height: 38,
                    width: 38,
                    decoration: BoxDecoration(
                      color: colors.secondaryContainer,
                      borderRadius: BorderRadius.circular(12),
                    ),
                    child: Icon(
                      Icons.bakery_dining_outlined,
                      color: colors.onSecondaryContainer,
                      size: 21,
                    ),
                  ),
                  const Spacer(),
                  Text(
                    '${product.stockLabel} u.',
                    style: TextStyle(
                      color: stockColor,
                      fontSize: 11,
                      fontWeight: FontWeight.w800,
                    ),
                  ),
                ],
              ),
              const Spacer(),
              Text(
                product.nombre,
                maxLines: 2,
                overflow: TextOverflow.ellipsis,
                style: const TextStyle(fontWeight: FontWeight.w900),
              ),
              const SizedBox(height: 4),
              Text(
                product.categoriaNombre?.trim().isNotEmpty == true
                    ? product.categoriaNombre!
                    : product.unitLabel,
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
                style: Theme.of(context).textTheme.bodySmall,
              ),
              const SizedBox(height: 10),
              Text(
                price == null
                    ? 'Elegir precio'
                    : 'S/ ${price.precio.toStringAsFixed(2)}',
                style: TextStyle(
                  color: colors.primary,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}

class _CartItem extends StatelessWidget {
  const _CartItem({
    required this.item,
    required this.enabled,
    required this.onIncrement,
    required this.onDecrement,
    required this.onRemove,
  });

  final SaleDetail item;
  final bool enabled;
  final VoidCallback onIncrement;
  final VoidCallback onDecrement;
  final VoidCallback onRemove;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Card(
      margin: const EdgeInsets.only(bottom: 10),
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 12, 10, 12),
        child: Row(
          children: [
            Expanded(
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    item.productoNombre,
                    maxLines: 1,
                    overflow: TextOverflow.ellipsis,
                    style: const TextStyle(fontWeight: FontWeight.w900),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    'S/ ${item.precioUnitario.toStringAsFixed(2)} c/u',
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                  const SizedBox(height: 10),
                  Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      IconButton.filledTonal(
                        tooltip: 'Reducir cantidad',
                        onPressed: enabled ? onDecrement : null,
                        icon: const Icon(Icons.remove),
                      ),
                      SizedBox(
                        width: 40,
                        child: Text(
                          '${item.cantidad}',
                          textAlign: TextAlign.center,
                          style: const TextStyle(fontWeight: FontWeight.w900),
                        ),
                      ),
                      IconButton.filledTonal(
                        tooltip: 'Aumentar cantidad',
                        onPressed: enabled ? onIncrement : null,
                        icon: const Icon(Icons.add),
                      ),
                    ],
                  ),
                ],
              ),
            ),
            const SizedBox(width: 8),
            Column(
              crossAxisAlignment: CrossAxisAlignment.end,
              children: [
                IconButton(
                  tooltip: 'Quitar producto',
                  onPressed: enabled ? onRemove : null,
                  icon: Icon(Icons.delete_outline, color: colors.error),
                ),
                const SizedBox(height: 12),
                Text(
                  'S/ ${item.subtotal.toStringAsFixed(2)}',
                  style: TextStyle(
                    color: colors.primary,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }
}

class _PaymentSelectors extends StatelessWidget {
  const _PaymentSelectors({required this.viewModel});

  final QuickSaleViewModel viewModel;

  @override
  Widget build(BuildContext context) {
    final paymentSelector = DropdownButtonFormField<PaymentMethod>(
      initialValue: viewModel.selectedPaymentMethod,
      isExpanded: true,
      decoration: const InputDecoration(
        labelText: 'Método de pago',
        prefixIcon: Icon(Icons.account_balance_wallet_outlined),
      ),
      items: viewModel.paymentMethods
          .map(
            (method) => DropdownMenuItem(
              value: method,
              child: Text(method.nombre, overflow: TextOverflow.ellipsis),
            ),
          )
          .toList(),
      onChanged: (value) {
        if (value != null) viewModel.selectPaymentMethod(value);
      },
    );
    final voucherSelector = DropdownButtonFormField<VoucherType>(
      initialValue: viewModel.selectedVoucherType,
      isExpanded: true,
      decoration: const InputDecoration(
        labelText: 'Comprobante',
        prefixIcon: Icon(Icons.receipt_long_outlined),
      ),
      items: viewModel.voucherTypes
          .map(
            (type) => DropdownMenuItem(
              value: type,
              child: Text(type.nombre, overflow: TextOverflow.ellipsis),
            ),
          )
          .toList(),
      onChanged: (value) {
        if (value != null) viewModel.selectVoucherType(value);
      },
    );

    return LayoutBuilder(
      builder: (context, constraints) {
        if (constraints.maxWidth >= 560) {
          return Row(
            children: [
              Expanded(child: paymentSelector),
              const SizedBox(width: 12),
              Expanded(child: voucherSelector),
            ],
          );
        }
        return Column(
          children: [
            paymentSelector,
            const SizedBox(height: 12),
            voucherSelector,
          ],
        );
      },
    );
  }
}

class _SaleTotalBar extends StatelessWidget {
  const _SaleTotalBar({
    required this.total,
    required this.itemCount,
    required this.submitting,
    required this.onSubmit,
  });

  final double total;
  final int itemCount;
  final bool submitting;
  final VoidCallback onSubmit;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return SafeArea(
      top: false,
      child: Container(
        padding: const EdgeInsets.fromLTRB(16, 12, 16, 16),
        decoration: BoxDecoration(
          color: colors.surface,
          border: Border(top: BorderSide(color: colors.outlineVariant)),
        ),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          children: [
            Row(
              children: [
                Text(
                  '$itemCount ${itemCount == 1 ? 'producto' : 'productos'}',
                  style: Theme.of(context).textTheme.bodySmall,
                ),
                const Spacer(),
                const Text('Total a cobrar'),
                const SizedBox(width: 10),
                Text(
                  'S/ ${total.toStringAsFixed(2)}',
                  style: TextStyle(
                    color: colors.primary,
                    fontSize: 20,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 10),
            AppButton(
              label: 'Registrar venta',
              icon: Icons.check_circle_outline,
              loading: submitting,
              onPressed: onSubmit,
            ),
          ],
        ),
      ),
    );
  }
}

class _LoadError extends StatelessWidget {
  const _LoadError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      children: [
        EmptyState(
          title: 'No se pudo cargar',
          message: message,
          icon: Icons.cloud_off_outlined,
        ),
        OutlinedButton.icon(
          onPressed: onRetry,
          icon: const Icon(Icons.refresh),
          label: const Text('Reintentar'),
        ),
      ],
    );
  }
}
