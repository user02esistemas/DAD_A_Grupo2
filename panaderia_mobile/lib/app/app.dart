import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/permissions/permission_service.dart';
import '../core/session/cash_session_store.dart';
import '../core/session/session_manager.dart';
import '../features/auth/repositories/auth_repository.dart';
import '../features/clients/repositories/client_repository.dart';
import '../features/cash/repositories/cash_repository.dart';
import '../features/dashboard/repositories/dashboard_repository.dart';
import '../features/employees/repositories/employee_repository.dart';
import '../features/products/repositories/product_repository.dart';
import '../features/sales/repositories/sale_repository.dart';
import 'app_router.dart';
import 'app_theme.dart';

class PanaderiaApp extends StatelessWidget {
  const PanaderiaApp({
    super.key,
    required this.sessionManager,
    required this.authRepository,
    required this.clientRepository,
    required this.cashRepository,
    required this.dashboardRepository,
    required this.employeeRepository,
    required this.productRepository,
    required this.saleRepository,
  });

  final SessionManager sessionManager;
  final AuthRepository authRepository;
  final ClientRepository clientRepository;
  final CashRepository cashRepository;
  final DashboardRepository dashboardRepository;
  final EmployeeRepository employeeRepository;
  final ProductRepository productRepository;
  final SaleRepository saleRepository;

  @override
  Widget build(BuildContext context) {
    final router = createRouter(sessionManager);

    return MultiProvider(
      providers: [
        ChangeNotifierProvider<SessionManager>.value(value: sessionManager),
        ChangeNotifierProvider<CashSessionStore>(
          create: (_) => CashSessionStore(),
        ),
        Provider<PermissionService>(
          create: (_) => PermissionService(sessionManager),
        ),
        Provider<AuthRepository>.value(value: authRepository),
        Provider<ClientRepository>.value(value: clientRepository),
        Provider<CashRepository>.value(value: cashRepository),
        Provider<DashboardRepository>.value(value: dashboardRepository),
        Provider<EmployeeRepository>.value(value: employeeRepository),
        Provider<ProductRepository>.value(value: productRepository),
        Provider<SaleRepository>.value(value: saleRepository),
      ],
      child: MaterialApp.router(
        debugShowCheckedModeBanner: false,
        title: 'Panadería Don Andrés',
        theme: AppTheme.light(),
        routerConfig: router,
      ),
    );
  }
}
