import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../core/session/session_manager.dart';
import '../features/auth/pages/login_page.dart';
import '../features/auth/repositories/auth_repository.dart';
import '../features/auth/viewmodels/login_view_model.dart';
import '../features/home/pages/home_page.dart';
import '../features/products/pages/product_list_page.dart';
import '../features/products/repositories/product_repository.dart';
import '../features/products/viewmodels/product_list_view_model.dart';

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
        builder: (context, state) => const HomePage(),
      ),
      GoRoute(
        path: '/products',
        builder: (context, state) => ChangeNotifierProvider(
          create: (context) => ProductListViewModel(context.read<ProductRepository>())..loadProducts(),
          child: const ProductListPage(),
        ),
      ),
    ],
    errorBuilder: (context, state) => Scaffold(
      appBar: AppBar(title: const Text('Ruta no encontrada')),
      body: Center(child: Text(state.error?.toString() ?? 'Página no encontrada')),
    ),
  );
}
