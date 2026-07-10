import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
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

    return Scaffold(
      appBar: AppBar(title: const Text('Productos')),
      drawer: const MainDrawer(currentRoute: '/products'),
      body: RefreshIndicator(
        onRefresh: () => viewModel.loadProducts(search: _searchController.text),
        child: ListView(
          padding: const EdgeInsets.all(16),
          children: [
            TextField(
              controller: _searchController,
              textInputAction: TextInputAction.search,
              decoration: InputDecoration(
                labelText: 'Buscar productos',
                prefixIcon: const Icon(Icons.search),
                suffixIcon: IconButton(
                  onPressed: () => viewModel.loadProducts(search: _searchController.text),
                  icon: const Icon(Icons.arrow_forward),
                ),
              ),
              onSubmitted: (value) => viewModel.loadProducts(search: value),
            ),
            const SizedBox(height: 16),
            if (viewModel.loading)
              const SizedBox(height: 360, child: LoadingView(message: 'Cargando productos...'))
            else if (viewModel.error != null)
              EmptyState(title: 'No se pudo cargar', message: viewModel.error, icon: Icons.error_outline)
            else if (viewModel.products.isEmpty)
              const EmptyState(title: 'Sin productos', message: 'No hay productos para mostrar.')
            else
              ...viewModel.products.map((product) => _ProductCard(product: product)),
          ],
        ),
      ),
    );
  }
}

class _ProductCard extends StatelessWidget {
  const _ProductCard({required this.product});

  final Product product;

  @override
  Widget build(BuildContext context) {
    final lowStock = product.stock <= 5;

    return Card(
      margin: const EdgeInsets.only(bottom: 12),
      child: ListTile(
        leading: CircleAvatar(
          backgroundColor: lowStock ? Colors.red.shade50 : Colors.amber.shade50,
          child: Icon(Icons.inventory_2_outlined, color: lowStock ? Colors.red.shade700 : Colors.amber.shade800),
        ),
        title: Text(product.nombre, style: const TextStyle(fontWeight: FontWeight.w900)),
        subtitle: Text([
          product.categoriaNombre,
          product.unidadMedidaAbreviatura ?? product.unidadMedidaNombre,
          product.descripcion,
        ].where((value) => value != null && value.trim().isNotEmpty).join(' · ')),
        trailing: Column(
          mainAxisAlignment: MainAxisAlignment.center,
          crossAxisAlignment: CrossAxisAlignment.end,
          children: [
            Text(product.stockLabel, style: const TextStyle(fontWeight: FontWeight.w900)),
            const Text('stock', style: TextStyle(fontSize: 12)),
          ],
        ),
      ),
    );
  }
}
