import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../core/session/session_manager.dart';
import '../features/auth/pages/login_page.dart';
import '../features/auth/repositories/auth_repository.dart';
import '../features/auth/viewmodels/login_view_model.dart';
import '../features/clients/pages/client_form_page.dart';
import '../features/clients/pages/client_list_page.dart';
import '../features/clients/repositories/client_repository.dart';
import '../features/clients/viewmodels/client_form_view_model.dart';
import '../features/clients/viewmodels/client_list_view_model.dart';
import '../features/cash/pages/cash_page.dart';
import '../features/cash/repositories/cash_repository.dart';
import '../features/cash/viewmodels/cash_view_model.dart';
import '../core/session/cash_session_store.dart';
import '../core/permissions/permission_service.dart';
import '../features/dashboard/pages/dashboard_page.dart';
import '../features/dashboard/repositories/dashboard_repository.dart';
import '../features/dashboard/viewmodels/dashboard_view_model.dart';
import '../features/employees/pages/employee_detail_page.dart';
import '../features/employees/pages/employee_form_page.dart';
import '../features/employees/pages/employee_list_page.dart';
import '../features/employees/repositories/employee_repository.dart';
import '../features/employees/viewmodels/employee_detail_view_model.dart';
import '../features/employees/viewmodels/employee_form_view_model.dart';
import '../features/employees/viewmodels/employee_list_view_model.dart';
import '../features/products/pages/product_detail_page.dart';
import '../features/products/pages/product_form_page.dart';
import '../features/products/pages/product_list_page.dart';
import '../features/products/pages/product_stock_page.dart';
import '../features/products/repositories/product_repository.dart';
import '../features/products/viewmodels/product_detail_view_model.dart';
import '../features/products/viewmodels/product_form_view_model.dart';
import '../features/products/viewmodels/product_list_view_model.dart';
import '../features/products/viewmodels/product_stock_view_model.dart';
import '../features/sales/pages/quick_sale_page.dart';
import '../features/sales/pages/sale_detail_page.dart';
import '../features/sales/pages/sale_history_page.dart';
import '../features/sales/repositories/sale_repository.dart';
import '../features/sales/viewmodels/quick_sale_view_model.dart';
import '../features/sales/viewmodels/sale_detail_view_model.dart';
import '../features/sales/viewmodels/sale_history_view_model.dart';

GoRouter createRouter(SessionManager sessionManager) {
  return GoRouter(
    initialLocation: sessionManager.isAuthenticated ? '/home' : '/login',
    refreshListenable: sessionManager,
    redirect: (context, state) {
      final loggedIn = sessionManager.isAuthenticated;
      final goingToLogin = state.matchedLocation == '/login';

      if (!loggedIn && !goingToLogin) return '/login';
      if (loggedIn && goingToLogin) return '/home';
      return null;
    },
    routes: [
      GoRoute(
        path: '/login',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) => LoginViewModel(context.read<AuthRepository>()),
          child: const LoginPage(),
        ),
      ),
      GoRoute(
        path: '/home',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) => DashboardViewModel(
            context.read<DashboardRepository>(),
            canLoad: context.read<PermissionService>().has('reportes.listar'),
          )..load(),
          child: const DashboardPage(),
        ),
      ),
      GoRoute(
        path: '/cash',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) => CashViewModel(
            context.read<CashRepository>(),
            context.read<CashSessionStore>(),
          )..loadStatus(),
          child: const CashPage(),
        ),
      ),
      GoRoute(
        path: '/products',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              ProductListViewModel(context.read<ProductRepository>())
                ..loadProducts(),
          child: const ProductListPage(),
        ),
      ),
      GoRoute(
        path: '/products/new',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              ProductFormViewModel(context.read<ProductRepository>())..load(),
          child: const ProductFormPage(),
        ),
      ),
      GoRoute(
        path: '/products/:id',
        builder: (context, state) {
          final productId = int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                ProductDetailViewModel(context.read<ProductRepository>())
                  ..load(productId),
            child: ProductDetailPage(productId: productId),
          );
        },
      ),
      GoRoute(
        path: '/products/:id/edit',
        builder: (context, state) {
          final productId = int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                ProductFormViewModel(context.read<ProductRepository>())
                  ..load(productId: productId),
            child: ProductFormPage(productId: productId),
          );
        },
      ),
      GoRoute(
        path: '/products/:id/stock',
        builder: (context, state) {
          final productId = int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                ProductStockViewModel(context.read<ProductRepository>())
                  ..load(productId),
            child: ProductStockPage(productId: productId),
          );
        },
      ),
      GoRoute(
        path: '/clients',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              ClientListViewModel(context.read<ClientRepository>())
                ..loadClients(),
          child: const ClientListPage(),
        ),
      ),
      GoRoute(
        path: '/clients/new',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              ClientFormViewModel(context.read<ClientRepository>())..load(),
          child: const ClientFormPage(),
        ),
      ),
      GoRoute(
        path: '/clients/:id/edit',
        builder: (context, state) {
          final clientId = int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                ClientFormViewModel(context.read<ClientRepository>())
                  ..load(clientId: clientId),
            child: ClientFormPage(clientId: clientId),
          );
        },
      ),
      GoRoute(
        path: '/employees',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              EmployeeListViewModel(context.read<EmployeeRepository>())
                ..initialize(),
          child: const EmployeeListPage(),
        ),
      ),
      GoRoute(
        path: '/employees/new',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              EmployeeFormViewModel(context.read<EmployeeRepository>())..load(),
          child: const EmployeeFormPage(),
        ),
      ),
      GoRoute(
        path: '/employees/:id',
        builder: (context, state) {
          final employeeId =
              int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                EmployeeDetailViewModel(context.read<EmployeeRepository>())
                  ..load(employeeId),
            child: EmployeeDetailPage(employeeId: employeeId),
          );
        },
      ),
      GoRoute(
        path: '/employees/:id/edit',
        builder: (context, state) {
          final employeeId =
              int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                EmployeeFormViewModel(context.read<EmployeeRepository>())
                  ..load(employeeId: employeeId),
            child: EmployeeFormPage(employeeId: employeeId),
          );
        },
      ),
      GoRoute(
        path: '/sales/history',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) =>
              SaleHistoryViewModel(context.read<SaleRepository>())..loadSales(),
          child: const SaleHistoryPage(),
        ),
      ),
      GoRoute(
        path: '/sales/new',
        builder: (context, state) => MultiProvider(
          providers: [
            ChangeNotifierProvider(
              create: (context) =>
                  ProductListViewModel(context.read<ProductRepository>())
                    ..loadProducts(),
            ),
            ChangeNotifierProvider(
              create: (context) =>
                  QuickSaleViewModel(context.read<SaleRepository>()),
            ),
          ],
          child: const QuickSalePage(),
        ),
      ),
      GoRoute(
        path: '/sales/:id',
        builder: (context, state) {
          final saleId = int.tryParse(state.pathParameters['id'] ?? '') ?? 0;
          return ChangeNotifierProvider(
            create: (context) =>
                SaleDetailViewModel(context.read<SaleRepository>()),
            child: SaleDetailPage(saleId: saleId),
          );
        },
      ),
    ],
    errorBuilder: (context, state) => Scaffold(
      appBar: AppBar(title: const Text('Ruta no encontrada')),
      body: Center(
        child: Text(state.error?.toString() ?? 'Página no encontrada'),
      ),
    ),
  );
}
