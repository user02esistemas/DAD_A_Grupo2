import 'package:flutter/material.dart';

import 'app/app.dart';
import 'core/network/api_client.dart';
import 'core/session/session_manager.dart';
import 'core/storage/session_storage.dart';
import 'features/auth/repositories/auth_repository.dart';
import 'features/clients/repositories/client_repository.dart';
import 'features/cash/repositories/cash_repository.dart';
import 'features/dashboard/repositories/dashboard_repository.dart';
import 'features/employees/repositories/employee_repository.dart';
import 'features/products/repositories/product_repository.dart';
import 'features/sales/repositories/sale_repository.dart';

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();

  const sessionStorage = SessionStorage();
  final sessionManager = SessionManager(sessionStorage);
  await sessionManager.loadSession();

  final apiClient = ApiClient(
    sessionStorage: sessionStorage,
    onUnauthorized: sessionManager.logout,
  );
  final authRepository = AuthRepository(
    apiClient: apiClient,
    sessionManager: sessionManager,
  );
  final clientRepository = ClientRepository(apiClient: apiClient);
  final cashRepository = CashRepository(apiClient: apiClient);
  final dashboardRepository = DashboardRepository(apiClient: apiClient);
  final employeeRepository = EmployeeRepository(apiClient: apiClient);
  final productRepository = ProductRepository(apiClient: apiClient);
  final saleRepository = SaleRepository(apiClient: apiClient);

  runApp(
    PanaderiaApp(
      sessionManager: sessionManager,
      authRepository: authRepository,
      clientRepository: clientRepository,
      cashRepository: cashRepository,
      dashboardRepository: dashboardRepository,
      employeeRepository: employeeRepository,
      productRepository: productRepository,
      saleRepository: saleRepository,
    ),
  );
}
