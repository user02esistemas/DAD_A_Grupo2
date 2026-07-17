import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/session/session_manager.dart';
import '../widgets/main_drawer.dart';

class HomePage extends StatelessWidget {
  const HomePage({super.key});

  @override
  Widget build(BuildContext context) {
    final sessionManager = context.watch<SessionManager>();
    final permissions = context.read<PermissionService>();
    final session = sessionManager.session;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Panadería Don Andrés'),
        actions: [
          IconButton(
            tooltip: 'Cerrar sesión',
            onPressed: () async {
              await sessionManager.logout();
              if (context.mounted) context.go('/login');
            },
            icon: const Icon(Icons.logout),
          ),
        ],
      ),
      drawer: const MainDrawer(currentRoute: '/home'),
      body: ListView(
        padding: const EdgeInsets.all(16),
        children: [
          Card(
            child: Padding(
              padding: const EdgeInsets.all(20),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Text(
                    'Bienvenido, ${session?.user.nombreUsuario ?? 'usuario'}',
                    style: Theme.of(context).textTheme.headlineSmall?.copyWith(
                      fontWeight: FontWeight.w900,
                    ),
                  ),
                  const SizedBox(height: 8),
                  Text(session?.user.nombreCompleto ?? 'Sesión activa'),
                  const SizedBox(height: 12),
                  Wrap(
                    spacing: 8,
                    runSpacing: 8,
                    children: (session?.roles ?? [])
                        .map((role) => Chip(label: Text(role.nombre)))
                        .toList(),
                  ),
                ],
              ),
            ),
          ),
          const SizedBox(height: 20),
          Text(
            'Módulos disponibles',
            style: Theme.of(
              context,
            ).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w900),
          ),
          const SizedBox(height: 12),
          _MenuGrid(
            items: [
              _MenuItem(
                title: 'Productos',
                subtitle: 'Consultar stock y precios',
                icon: Icons.inventory_2_outlined,
                visible: permissions.has('productos.listar'),
                onTap: () => context.go('/products'),
              ),
              _MenuItem(
                title: 'Clientes',
                subtitle: 'Consultar y registrar clientes',
                icon: Icons.people_outline,
                visible: permissions.has('clientes.listar'),
                onTap: () => context.go('/clients'),
              ),
              _MenuItem(
                title: 'Trabajadores',
                subtitle: 'Administrar equipo y cargos',
                icon: Icons.badge_outlined,
                visible: permissions.has('trabajadores.listar'),
                onTap: () => context.go('/employees'),
              ),
              _MenuItem(
                title: 'Ventas',
                subtitle: 'Próximo módulo',
                icon: Icons.point_of_sale_outlined,
                visible:
                    permissions.has('ventas.crear') ||
                    permissions.has('ventas.listar'),
                onTap: null,
              ),
              _MenuItem(
                title: 'Reportes',
                subtitle: 'Próximo módulo',
                icon: Icons.bar_chart_outlined,
                visible: permissions.has('reportes.listar'),
                onTap: null,
              ),
            ],
          ),
        ],
      ),
    );
  }
}

class _MenuGrid extends StatelessWidget {
  const _MenuGrid({required this.items});

  final List<_MenuItem> items;

  @override
  Widget build(BuildContext context) {
    final visibleItems = items.where((item) => item.visible).toList();

    if (visibleItems.isEmpty) {
      return const Card(
        child: Padding(
          padding: EdgeInsets.all(20),
          child: Text('Tu usuario no tiene módulos móviles habilitados.'),
        ),
      );
    }

    return GridView.builder(
      shrinkWrap: true,
      physics: const NeverScrollableScrollPhysics(),
      itemCount: visibleItems.length,
      gridDelegate: const SliverGridDelegateWithFixedCrossAxisCount(
        crossAxisCount: 2,
        mainAxisSpacing: 12,
        crossAxisSpacing: 12,
        childAspectRatio: 1.05,
      ),
      itemBuilder: (context, index) {
        final item = visibleItems[index];
        return Card(
          child: InkWell(
            borderRadius: BorderRadius.circular(24),
            onTap: item.onTap,
            child: Padding(
              padding: const EdgeInsets.all(16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Icon(
                    item.icon,
                    size: 32,
                    color: Theme.of(context).colorScheme.primary,
                  ),
                  const Spacer(),
                  Text(
                    item.title,
                    style: const TextStyle(fontWeight: FontWeight.w900),
                  ),
                  const SizedBox(height: 4),
                  Text(
                    item.subtitle,
                    style: Theme.of(context).textTheme.bodySmall,
                  ),
                ],
              ),
            ),
          ),
        );
      },
    );
  }
}

class _MenuItem {
  const _MenuItem({
    required this.title,
    required this.subtitle,
    required this.icon,
    required this.visible,
    required this.onTap,
  });

  final String title;
  final String subtitle;
  final IconData icon;
  final bool visible;
  final VoidCallback? onTap;
}
