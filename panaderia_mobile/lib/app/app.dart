import 'package:flutter/material.dart';
import 'package:provider/provider.dart';

import '../core/permissions/permission_service.dart';
import '../core/session/session_manager.dart';
import '../features/auth/repositories/auth_repository.dart';
import '../features/products/repositories/product_repository.dart';
import 'app_router.dart';
import 'app_theme.dart';

class PanaderiaApp extends StatelessWidget {
  const PanaderiaApp({
    super.key,
    required this.sessionManager,
    required this.authRepository,
    required this.productRepository,
  });

  final SessionManager sessionManager;
  final AuthRepository authRepository;
  final ProductRepository productRepository;

  @override
  Widget build(BuildContext context) {
    final router = createRouter(sessionManager);

    return MultiProvider(
      providers: [
        ChangeNotifierProvider<SessionManager>.value(value: sessionManager),
        Provider<PermissionService>(create: (_) => PermissionService(sessionManager)),
        Provider<AuthRepository>.value(value: authRepository),
        Provider<ProductRepository>.value(value: productRepository),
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
