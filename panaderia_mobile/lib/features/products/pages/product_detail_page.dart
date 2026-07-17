import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../../core/config/environment.dart';
import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../models/product.dart';
import '../viewmodels/product_detail_view_model.dart';

class ProductDetailPage extends StatelessWidget {
  const ProductDetailPage({super.key, required this.productId});

  final int productId;

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ProductDetailViewModel>();
    final product = viewModel.product;
    final permissions = context.read<PermissionService>();
    final canEdit = permissions.has('productos.editar');
    final canDelete = permissions.has('productos.eliminar');

    return Scaffold(
      appBar: AppBar(
        title: const Text('Detalle del producto'),
        actions: [
          if (product != null && canEdit)
            IconButton(
              tooltip: 'Editar producto',
              onPressed: () => _edit(context, viewModel, product),
              icon: const Icon(Icons.edit_outlined),
            ),
          if (product != null && canDelete)
            IconButton(
              tooltip: 'Eliminar producto',
              onPressed: viewModel.deleting
                  ? null
                  : () => _delete(context, viewModel, product),
              icon: const Icon(Icons.delete_outline),
            ),
        ],
      ),
      body: viewModel.loading
          ? const LoadingView(message: 'Consultando producto y stock...')
          : viewModel.error != null
          ? _ProductError(
              message: viewModel.error!,
              onRetry: () => viewModel.load(productId),
            )
          : product == null
          ? const EmptyState(
              title: 'Producto no encontrado',
              icon: Icons.inventory_2_outlined,
            )
          : RefreshIndicator(
              onRefresh: () => viewModel.load(productId),
              child: ListView(
                physics: const AlwaysScrollableScrollPhysics(),
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
                children: [
                  _ProductHero(
                    product: product,
                    stock: viewModel.stock ?? product.stock,
                  ),
                  if (canEdit) ...[
                    const SizedBox(height: 12),
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(14),
                        child: Row(
                          children: [
                            Expanded(
                              child: OutlinedButton.icon(
                                onPressed: () =>
                                    _edit(context, viewModel, product),
                                icon: const Icon(Icons.edit_outlined),
                                label: const Text('Editar'),
                              ),
                            ),
                            const SizedBox(width: 10),
                            Expanded(
                              child: FilledButton.tonalIcon(
                                onPressed: () =>
                                    _editStock(context, viewModel, product),
                                icon: const Icon(Icons.sync),
                                label: const Text('Stock'),
                              ),
                            ),
                          ],
                        ),
                      ),
                    ),
                  ],
                  const SizedBox(height: 18),
                  Text(
                    'Información del producto',
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: [
                      Expanded(
                        child: _InfoCard(
                          icon: Icons.category_outlined,
                          label: 'Categoría',
                          value:
                              product.categoriaNombre?.trim().isNotEmpty == true
                              ? product.categoriaNombre!
                              : 'Sin categoría',
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: _InfoCard(
                          icon: Icons.straighten_outlined,
                          label: 'Unidad',
                          value: product.unitLabel,
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Row(
                    children: [
                      Expanded(
                        child: _InfoCard(
                          icon: Icons.scale_outlined,
                          label: 'Medida',
                          value: product.medida == null
                              ? 'No especificada'
                              : '${product.medida} ${product.unidadMedidaAbreviatura ?? ''}'
                                    .trim(),
                        ),
                      ),
                      const SizedBox(width: 10),
                      Expanded(
                        child: _InfoCard(
                          icon: Icons.shopping_basket_outlined,
                          label: 'Venta mínima',
                          value: '${product.unidadVentaMinima ?? 1}',
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 22),
                  Text(
                    'Precios disponibles',
                    style: Theme.of(context).textTheme.titleLarge?.copyWith(
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 10),
                  if (product.precios.isEmpty)
                    const Card(
                      child: Padding(
                        padding: EdgeInsets.all(18),
                        child: Row(
                          children: [
                            Icon(Icons.sell_outlined),
                            SizedBox(width: 12),
                            Expanded(
                              child: Text(
                                'Este producto todavía no tiene precios registrados.',
                              ),
                            ),
                          ],
                        ),
                      ),
                    )
                  else
                    ...product.precios.map(
                      (price) => Card(
                        margin: const EdgeInsets.only(bottom: 10),
                        child: ListTile(
                          leading: CircleAvatar(
                            backgroundColor: Colors.green.shade50,
                            child: Icon(
                              Icons.payments_outlined,
                              color: Colors.green.shade700,
                            ),
                          ),
                          title: Text(
                            price.nombrePrecio.isEmpty
                                ? 'Precio'
                                : price.nombrePrecio,
                            style: const TextStyle(fontWeight: FontWeight.w800),
                          ),
                          trailing: Text(
                            NumberFormat.currency(
                              locale: 'es_PE',
                              symbol: 'S/ ',
                            ).format(price.precio),
                            style: TextStyle(
                              color: Colors.green.shade800,
                              fontSize: 18,
                              fontWeight: FontWeight.w900,
                            ),
                          ),
                        ),
                      ),
                    ),
                  if (product.descripcion?.trim().isNotEmpty == true) ...[
                    const SizedBox(height: 12),
                    Text(
                      'Descripción',
                      style: Theme.of(context).textTheme.titleLarge?.copyWith(
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    const SizedBox(height: 10),
                    Card(
                      child: Padding(
                        padding: const EdgeInsets.all(18),
                        child: Text(product.descripcion!),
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
    ProductDetailViewModel viewModel,
    Product product,
  ) async {
    final changed = await context.push<bool>(
      '/products/${product.productoId}/edit',
    );
    if (changed == true && context.mounted) {
      await viewModel.load(product.productoId);
    }
  }

  Future<void> _editStock(
    BuildContext context,
    ProductDetailViewModel viewModel,
    Product product,
  ) async {
    final changed = await context.push<bool>(
      '/products/${product.productoId}/stock',
    );
    if (changed == true && context.mounted) {
      await viewModel.load(product.productoId);
    }
  }

  Future<void> _delete(
    BuildContext context,
    ProductDetailViewModel viewModel,
    Product product,
  ) async {
    final confirmed = await showDialog<bool>(
      context: context,
      builder: (dialogContext) => AlertDialog(
        icon: const Icon(Icons.delete_outline),
        title: const Text('Eliminar producto'),
        content: Text(
          '¿Deseas desactivar "${product.nombre}"? El producto se mantendrá visible hasta que el servidor confirme la operación.',
        ),
        actions: [
          TextButton(
            onPressed: () => Navigator.of(dialogContext).pop(false),
            child: const Text('Cancelar'),
          ),
          FilledButton(
            style: FilledButton.styleFrom(backgroundColor: Colors.red.shade700),
            onPressed: () => Navigator.of(dialogContext).pop(true),
            child: const Text('Eliminar'),
          ),
        ],
      ),
    );
    if (confirmed != true || !context.mounted) return;

    final deleted = await viewModel.deleteProduct();
    if (!context.mounted) return;
    if (!deleted) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo eliminar el producto.',
      );
      return;
    }
    AppFeedback.showSuccess(context, 'Producto eliminado correctamente.');
    context.pop(true);
  }
}

class _ProductHero extends StatelessWidget {
  const _ProductHero({required this.product, required this.stock});

  final Product product;
  final int stock;

  @override
  Widget build(BuildContext context) {
    final lowStock = stock <= 5;
    final stockColor = lowStock ? Colors.red.shade700 : Colors.green.shade700;
    final imageUrl = _resolveImageUrl(product.foto);

    return Card(
      clipBehavior: Clip.antiAlias,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          SizedBox(
            height: 190,
            width: double.infinity,
            child: imageUrl == null
                ? Container(
                    color: Colors.amber.shade50,
                    child: Icon(
                      Icons.bakery_dining,
                      size: 72,
                      color: Colors.amber.shade800,
                    ),
                  )
                : Image.network(
                    imageUrl,
                    fit: BoxFit.cover,
                    loadingBuilder: (context, child, progress) =>
                        progress == null
                        ? child
                        : const Center(child: CircularProgressIndicator()),
                    errorBuilder: (context, error, stackTrace) => Container(
                      color: Colors.amber.shade50,
                      child: Icon(
                        Icons.broken_image_outlined,
                        size: 60,
                        color: Colors.amber.shade800,
                      ),
                    ),
                  ),
          ),
          Padding(
            padding: const EdgeInsets.all(20),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  product.nombre,
                  style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 12),
                Container(
                  padding: const EdgeInsets.symmetric(
                    horizontal: 12,
                    vertical: 9,
                  ),
                  decoration: BoxDecoration(
                    color: lowStock ? Colors.red.shade50 : Colors.green.shade50,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Row(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      Icon(
                        lowStock
                            ? Icons.warning_amber_rounded
                            : Icons.check_circle_outline,
                        size: 19,
                        color: stockColor,
                      ),
                      const SizedBox(width: 7),
                      Text(
                        '$stock unidades · ${lowStock ? 'Bajo stock' : 'Disponible'}',
                        style: TextStyle(
                          color: stockColor,
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                    ],
                  ),
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }

  String? _resolveImageUrl(String? value) {
    final path = value?.trim();
    if (path == null || path.isEmpty) return null;
    final uri = Uri.tryParse(path);
    if (uri != null && uri.hasScheme) return path;
    return '${Environment.apiBaseUrl}${path.startsWith('/') ? '' : '/'}$path';
  }
}

class _InfoCard extends StatelessWidget {
  const _InfoCard({
    required this.icon,
    required this.label,
    required this.value,
  });

  final IconData icon;
  final String label;
  final String value;

  @override
  Widget build(BuildContext context) {
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(icon, color: Theme.of(context).colorScheme.primary),
            const SizedBox(height: 10),
            Text(label, style: Theme.of(context).textTheme.bodySmall),
            const SizedBox(height: 3),
            Text(
              value,
              maxLines: 2,
              overflow: TextOverflow.ellipsis,
              style: const TextStyle(fontWeight: FontWeight.w900),
            ),
          ],
        ),
      ),
    );
  }
}

class _ProductError extends StatelessWidget {
  const _ProductError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        EmptyState(
          title: 'No se pudo cargar el producto',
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
