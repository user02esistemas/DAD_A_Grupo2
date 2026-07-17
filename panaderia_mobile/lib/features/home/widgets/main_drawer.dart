import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/session/cash_session_store.dart';
import '../../../core/session/session_manager.dart';

class MainDrawer extends StatelessWidget {
  const MainDrawer({super.key, required this.currentRoute});

  final String currentRoute;

  @override
  Widget build(BuildContext context) {
    final sessionManager = context.watch<SessionManager>();
    final permissions = context.read<PermissionService>();
    final session = sessionManager.session;

    final items = <_DrawerItem>[
      _DrawerItem(
        title: 'Dashboard',
        icon: Icons.dashboard_outlined,
        route: '/home',
        visible: true,
      ),
      _DrawerItem(
        title: 'Productos',
        icon: Icons.inventory_2_outlined,
        route: '/products',
        visible: permissions.has('productos.listar'),
      ),
      _DrawerItem(
        title: 'Clientes',
        icon: Icons.people_outline,
        route: '/clients',
        visible: permissions.has('clientes.listar'),
      ),
      _DrawerItem(
        title: 'Trabajadores',
        icon: Icons.badge_outlined,
        route: '/employees',
        visible: permissions.has('trabajadores.listar'),
      ),
      _DrawerItem(
        title: 'Caja',
        icon: Icons.account_balance_wallet_outlined,
        route: '/cash',
        visible:
            permissions.has('caja.abrir') ||
            permissions.has('caja.cerrar') ||
            permissions.has('caja.reportes.listar'),
      ),
      _DrawerItem(
        title: 'Ventas',
        icon: Icons.point_of_sale_outlined,
        route: '/sales/history',
        visible:
            permissions.has('ventas.crear') || permissions.has('ventas.listar'),
      ),
      _DrawerItem(
        title: 'Reportes',
        icon: Icons.bar_chart_outlined,
        route: null,
        visible: permissions.has('reportes.listar'),
      ),
    ];

    return Drawer(
      width: 304,
      child: SafeArea(
        child: Column(
          children: [
            Padding(
              padding: const EdgeInsets.fromLTRB(20, 20, 20, 16),
              child: Row(
                children: [
                  Container(
                    height: 52,
                    width: 52,
                    decoration: BoxDecoration(
                      color: Theme.of(context).colorScheme.primary,
                      borderRadius: BorderRadius.circular(18),
                    ),
                    child: const Icon(Icons.bakery_dining, color: Colors.white),
                  ),
                  const SizedBox(width: 12),
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const Text(
                          'Panadería Don Andrés',
                          style: TextStyle(fontWeight: FontWeight.w900),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          session?.user.nombreUsuario ?? 'Usuario',
                          overflow: TextOverflow.ellipsis,
                          style: Theme.of(context).textTheme.bodySmall,
                        ),
                      ],
                    ),
                  ),
                ],
              ),
            ),
            const Divider(height: 1),
            Expanded(
              child: ListView(
                padding: const EdgeInsets.symmetric(vertical: 12),
                children: [
                  for (final item in items.where((item) => item.visible))
                    _DrawerTile(
                      item: item,
                      selected: item.route == currentRoute,
                    ),
                ],
              ),
            ),
            const Divider(height: 1),
            Padding(
              padding: const EdgeInsets.all(12),
              child: ListTile(
                shape: RoundedRectangleBorder(
                  borderRadius: BorderRadius.circular(16),
                ),
                leading: const Icon(Icons.logout),
                title: const Text(
                  'Cerrar sesión',
                  style: TextStyle(fontWeight: FontWeight.w800),
                ),
                onTap: () async {
                  Navigator.of(context).pop();
                  context.read<CashSessionStore>().clear();
                  await sessionManager.logout();
                  if (context.mounted) context.go('/login');
                },
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _DrawerTile extends StatelessWidget {
  const _DrawerTile({required this.item, required this.selected});

  final _DrawerItem item;
  final bool selected;

  @override
  Widget build(BuildContext context) {
    final colorScheme = Theme.of(context).colorScheme;

    return Padding(
      padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 2),
      child: ListTile(
        selected: selected,
        selectedTileColor: colorScheme.primaryContainer,
        selectedColor: colorScheme.onPrimaryContainer,
        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(16)),
        leading: Icon(item.icon),
        title: Text(
          item.title,
          style: const TextStyle(fontWeight: FontWeight.w800),
        ),
        trailing: item.route == null
            ? const Text('Próx.', style: TextStyle(fontSize: 12))
            : null,
        onTap: () {
          Navigator.of(context).pop();
          if (item.route != null && !selected) {
            context.go(item.route!);
          }
        },
      ),
    );
  }
}

class _DrawerItem {
  const _DrawerItem({
    required this.title,
    required this.icon,
    required this.route,
    required this.visible,
  });

  final String title;
  final IconData icon;
  final String? route;
  final bool visible;
}
