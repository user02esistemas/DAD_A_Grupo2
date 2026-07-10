import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/app_text_field.dart';
import '../viewmodels/login_view_model.dart';

class LoginPage extends StatefulWidget {
  const LoginPage({super.key});

  @override
  State<LoginPage> createState() => _LoginPageState();
}

class _LoginPageState extends State<LoginPage> {
  final _formKey = GlobalKey<FormState>();
  final _userController = TextEditingController();
  final _passwordController = TextEditingController();

  @override
  void dispose() {
    _userController.dispose();
    _passwordController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<LoginViewModel>();

    return Scaffold(
      body: SafeArea(
        child: Center(
          child: SingleChildScrollView(
            padding: const EdgeInsets.all(24),
            child: ConstrainedBox(
              constraints: const BoxConstraints(maxWidth: 420),
              child: Card(
                child: Padding(
                  padding: const EdgeInsets.all(24),
                  child: Form(
                    key: _formKey,
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        const _BrandHeader(),
                        const SizedBox(height: 28),
                        Text('Iniciar sesión', style: Theme.of(context).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.w900)),
                        const SizedBox(height: 8),
                        Text('Ingresa con tu usuario del sistema.', style: Theme.of(context).textTheme.bodyMedium),
                        const SizedBox(height: 24),
                        AppTextField(
                          controller: _userController,
                          label: 'Usuario',
                          icon: Icons.person_outline,
                          textInputAction: TextInputAction.next,
                          validator: (value) => value == null || value.trim().isEmpty ? 'Ingresa tu usuario.' : null,
                        ),
                        const SizedBox(height: 16),
                        AppTextField(
                          controller: _passwordController,
                          label: 'Contraseña',
                          icon: Icons.lock_outline,
                          obscureText: true,
                          validator: (value) => value == null || value.isEmpty ? 'Ingresa tu contraseña.' : null,
                        ),
                        const SizedBox(height: 24),
                        AppButton(
                          label: 'Ingresar',
                          icon: Icons.login,
                          loading: viewModel.loading,
                          onPressed: () => _submit(viewModel),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
          ),
        ),
      ),
    );
  }

  Future<void> _submit(LoginViewModel viewModel) async {
    if (!_formKey.currentState!.validate()) return;

    final error = await viewModel.login(_userController.text.trim(), _passwordController.text);
    if (!mounted) return;

    if (error != null) {
      AppFeedback.showError(context, error);
      return;
    }

    AppFeedback.showSuccess(context, 'Bienvenido al sistema.');
    context.go('/home');
  }
}

class _BrandHeader extends StatelessWidget {
  const _BrandHeader();

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Container(
          height: 54,
          width: 54,
          decoration: BoxDecoration(
            color: Theme.of(context).colorScheme.primary,
            borderRadius: BorderRadius.circular(18),
          ),
          child: const Icon(Icons.bakery_dining, color: Colors.white),
        ),
        const SizedBox(width: 14),
        const Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text('Panadería', style: TextStyle(fontWeight: FontWeight.w800)),
            Text('Don Andrés', style: TextStyle(fontSize: 20, fontWeight: FontWeight.w900)),
          ],
        ),
      ],
    );
  }
}
