import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../../core/widgets/pagination_controls.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/product.dart';
import '../viewmodels/product_list_view_model.dart';

class ProductListPage extends StatefulWidget {
  const ProductListPage({super.key});

  @override
  State<ProductListPage> createState() => _ProductListPageState();
}

class _ProductListPageState extends State<ProductListPage> {
  final _searchController = TextEditingController();

  @override
  void dispose() {
    _searchController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ProductListViewModel>();
    final permissions = context.read<PermissionService>();
    final canCreate = permissions.has('productos.crear');

    return Scaffold(
      appBar: AppBar(
        title: const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Productos'),
            Text(
              'Catálogo y disponibilidad',
              style: TextStyle(fontSize: 12, fontWeight: FontWeight.w500),
            ),
          ],
        ),
      ),
      drawer: const MainDrawer(currentRoute: '/products'),
      floatingActionButton: canCreate
          ? SafeArea(
              child: FloatingActionButton(
                tooltip: 'Agregar producto',
                onPressed: () => _openCreate(context, viewModel),
                child: const Icon(Icons.add_business_outlined),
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
              _ProductSummary(
                total: viewModel.total,
                lowStock: viewModel.lowStockCount,
              ),
              const SizedBox(height: 16),
              TextField(
                controller: _searchController,
                textInputAction: TextInputAction.search,
                decoration: InputDecoration(
                  hintText: 'Buscar por nombre o descripción',
                  labelText: 'Buscar productos',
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
                            viewModel.searchProducts('');
                          },
                          icon: const Icon(Icons.close),
                        ),
                ),
                onChanged: (_) => setState(() {}),
                onSubmitted: (_) => _search(viewModel),
              ),
              const SizedBox(height: 20),
              if (viewModel.loading)
                const SizedBox(
                  height: 360,
                  child: LoadingView(message: 'Cargando productos...'),
                )
              else if (viewModel.error != null)
                _ErrorContent(
                  message: viewModel.error!,
                  onRetry: () => _load(viewModel),
                )
              else if (viewModel.products.isEmpty)
                const SizedBox(
                  height: 320,
                  child: EmptyState(
                    title: 'No encontramos productos',
                    message:
                        'Prueba con otra búsqueda o desliza hacia abajo para actualizar.',
                    icon: Icons.inventory_2_outlined,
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
                      'Toca para ver detalle',
                      style: Theme.of(context).textTheme.bodySmall,
                    ),
                  ],
                ),
                const SizedBox(height: 10),
                ...viewModel.products.map(
                  (product) => _ProductCard(
                    product: product,
                    onTap: () => _openDetail(context, viewModel, product),
                  ),
                ),
                PaginationControls(
                  currentPage: viewModel.page,
                  totalPages: viewModel.totalPages,
                  onPrevious: viewModel.page > 1
                      ? () => viewModel.previousPage()
                      : null,
                  onNext: viewModel.page < viewModel.totalPages
                      ? () => viewModel.nextPage()
                      : null,
                ),
              ],
            ],
          ),
        ),
      ),
    );
  }

  Future<void> _load(ProductListViewModel viewModel) {
    FocusScope.of(context).unfocus();
    return viewModel.loadProducts(search: _searchController.text);
  }

  Future<void> _search(ProductListViewModel viewModel) {
    FocusScope.of(context).unfocus();
    return viewModel.searchProducts(_searchController.text);
  }

  Future<void> _openCreate(
    BuildContext context,
    ProductListViewModel viewModel,
  ) async {
    final saved = await context.push<bool>('/products/new');
    if (saved == true && mounted) {
      await viewModel.refreshAfterMutation(created: true);
    }
  }

  Future<void> _openDetail(
    BuildContext context,
    ProductListViewModel viewModel,
    Product product,
  ) async {
    final changed = await context.push<bool>('/products/${product.productoId}');
    if (changed == true && mounted) {
      await viewModel.refreshAfterMutation();
    }
  }
}

class _ProductSummary extends StatelessWidget {
  const _ProductSummary({required this.total, required this.lowStock});

  final int total;
  final int lowStock;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        gradient: LinearGradient(
          colors: [colors.primary, const Color(0xFF92400E)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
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
              Icons.inventory_2_outlined,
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
                  'Inventario móvil',
                  style: TextStyle(
                    color: Colors.white70,
                    fontWeight: FontWeight.w700,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  '$total productos disponibles',
                  style: const TextStyle(
                    color: Colors.white,
                    fontSize: 19,
                    fontWeight: FontWeight.w900,
                  ),
                ),
              ],
            ),
          ),
          if (lowStock > 0)
            Container(
              padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 7),
              decoration: BoxDecoration(
                color: Colors.white,
                borderRadius: BorderRadius.circular(14),
              ),
              child: Text(
                '$lowStock bajo stock',
                style: TextStyle(
                  color: Colors.red.shade700,
                  fontSize: 12,
                  fontWeight: FontWeight.w900,
                ),
              ),
            ),
        ],
      ),
    );
  }
}

class _ProductCard extends StatelessWidget {
  const _ProductCard({required this.product, required this.onTap});

  final Product product;
  final VoidCallback onTap;

  @override
  Widget build(BuildContext context) {
    final color = product.hasLowStock
        ? Colors.red.shade700
        : Colors.green.shade700;

    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onTap,
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Container(
                height: 58,
                width: 58,
                decoration: BoxDecoration(
                  color: product.hasLowStock
                      ? Colors.red.shade50
                      : Colors.amber.shade50,
                  borderRadius: BorderRadius.circular(18),
                ),
                child: Icon(
                  Icons.bakery_dining_outlined,
                  color: product.hasLowStock
                      ? Colors.red.shade700
                      : Colors.amber.shade800,
                ),
              ),
              const SizedBox(width: 14),
              Expanded(
                child: Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Text(
                      product.nombre,
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: const TextStyle(
                        fontSize: 16,
                        fontWeight: FontWeight.w900,
                      ),
                    ),
                    const SizedBox(height: 5),
                    Text(
                      product.categoriaNombre?.trim().isNotEmpty == true
                          ? product.categoriaNombre!
                          : 'Sin categoría',
                      maxLines: 1,
                      overflow: TextOverflow.ellipsis,
                      style: Theme.of(context).textTheme.bodyMedium,
                    ),
                    const SizedBox(height: 7),
                    Row(
                      children: [
                        Icon(
                          Icons.straighten_outlined,
                          size: 15,
                          color: Theme.of(context).colorScheme.onSurfaceVariant,
                        ),
                        const SizedBox(width: 4),
                        Expanded(
                          child: Text(
                            product.unitLabel,
                            maxLines: 1,
                            overflow: TextOverflow.ellipsis,
                            style: Theme.of(context).textTheme.bodySmall,
                          ),
                        ),
                      ],
                    ),
                  ],
                ),
              ),
              const SizedBox(width: 12),
              Column(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: [
                  Text(
                    product.stockLabel,
                    style: TextStyle(
                      color: color,
                      fontSize: 18,
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  Text(
                    product.hasLowStock ? 'Bajo stock' : 'En stock',
                    style: TextStyle(
                      color: color,
                      fontSize: 11,
                      fontWeight: FontWeight.w700,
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

class _ErrorContent extends StatelessWidget {
  const _ErrorContent({required this.message, required this.onRetry});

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
