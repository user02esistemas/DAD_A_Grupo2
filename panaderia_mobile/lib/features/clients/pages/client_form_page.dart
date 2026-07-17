import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/app_text_field.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../models/client.dart';
import '../models/document_type.dart';
import '../viewmodels/client_form_view_model.dart';

class ClientFormPage extends StatefulWidget {
  const ClientFormPage({super.key, this.clientId});

  final int? clientId;

  bool get isEditing => clientId != null;

  @override
  State<ClientFormPage> createState() => _ClientFormPageState();
}

class _ClientFormPageState extends State<ClientFormPage> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _lastNameController = TextEditingController();
  final _documentController = TextEditingController();
  final _emailController = TextEditingController();
  final _phoneController = TextEditingController();
  final _addressController = TextEditingController();

  bool _populated = false;
  int? _selectedDocumentTypeId;

  @override
  void dispose() {
    _nameController.dispose();
    _lastNameController.dispose();
    _documentController.dispose();
    _emailController.dispose();
    _phoneController.dispose();
    _addressController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ClientFormViewModel>();

    if (!_populated &&
        !viewModel.loading &&
        viewModel.error == null &&
        viewModel.documentTypes.isNotEmpty) {
      _populate(viewModel);
    }

    return Scaffold(
      appBar: AppBar(
        title: Text(widget.isEditing ? 'Editar cliente' : 'Nuevo cliente'),
      ),
      body: viewModel.loading
          ? const LoadingView(message: 'Preparando formulario...')
          : viewModel.error != null && !_populated
          ? _FormError(
              message: viewModel.error!,
              onRetry: () => viewModel.load(clientId: widget.clientId),
            )
          : SafeArea(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
                child: Form(
                  key: _formKey,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      _FormHeader(isEditing: widget.isEditing),
                      const SizedBox(height: 22),
                      Text(
                        'Datos personales',
                        style: Theme.of(context).textTheme.titleLarge?.copyWith(
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        controller: _nameController,
                        label: 'Nombres *',
                        icon: Icons.person_outline,
                        textCapitalization: TextCapitalization.words,
                        textInputAction: TextInputAction.next,
                        validator: _requiredText,
                      ),
                      const SizedBox(height: 14),
                      AppTextField(
                        controller: _lastNameController,
                        label: 'Apellidos *',
                        icon: Icons.badge_outlined,
                        textCapitalization: TextCapitalization.words,
                        textInputAction: TextInputAction.next,
                        validator: _requiredText,
                      ),
                      const SizedBox(height: 14),
                      DropdownButtonFormField<int>(
                        initialValue: _selectedDocumentTypeId,
                        isExpanded: true,
                        decoration: const InputDecoration(
                          labelText: 'Tipo de documento *',
                          prefixIcon: Icon(Icons.assignment_ind_outlined),
                        ),
                        items: viewModel.documentTypes
                            .map(
                              (type) => DropdownMenuItem<int>(
                                value: type.tipoDocumentoId,
                                child: Text(type.nombre),
                              ),
                            )
                            .toList(),
                        onChanged: viewModel.saving
                            ? null
                            : (value) {
                                setState(() {
                                  _selectedDocumentTypeId = value;
                                  _documentController.clear();
                                });
                              },
                        validator: (value) => value == null
                            ? 'Selecciona un tipo de documento.'
                            : null,
                      ),
                      const SizedBox(height: 14),
                      AppTextField(
                        controller: _documentController,
                        label: _documentLabel(viewModel.documentTypes),
                        icon: Icons.numbers,
                        keyboardType: TextInputType.number,
                        textInputAction: TextInputAction.next,
                        maxLength: _selectedDocumentLength(
                          viewModel.documentTypes,
                        ),
                        inputFormatters: [
                          FilteringTextInputFormatter.digitsOnly,
                        ],
                        validator: (value) =>
                            _validateDocument(value, viewModel.documentTypes),
                      ),
                      const SizedBox(height: 8),
                      Text(
                        'Contacto',
                        style: Theme.of(context).textTheme.titleLarge?.copyWith(
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        controller: _phoneController,
                        label: 'Teléfono *',
                        icon: Icons.phone_outlined,
                        keyboardType: TextInputType.phone,
                        textInputAction: TextInputAction.next,
                        maxLength: 9,
                        inputFormatters: [
                          FilteringTextInputFormatter.digitsOnly,
                        ],
                        validator: _validatePhone,
                      ),
                      const SizedBox(height: 8),
                      AppTextField(
                        controller: _emailController,
                        label: 'Correo electrónico *',
                        icon: Icons.email_outlined,
                        keyboardType: TextInputType.emailAddress,
                        textInputAction: TextInputAction.next,
                        autofillHints: const [AutofillHints.email],
                        validator: _validateEmail,
                      ),
                      const SizedBox(height: 14),
                      AppTextField(
                        controller: _addressController,
                        label: 'Dirección *',
                        icon: Icons.location_on_outlined,
                        textCapitalization: TextCapitalization.sentences,
                        keyboardType: TextInputType.streetAddress,
                        maxLines: 3,
                        validator: _validateAddress,
                      ),
                      if (viewModel.error != null) ...[
                        const SizedBox(height: 16),
                        _InlineError(message: viewModel.error!),
                      ],
                      const SizedBox(height: 24),
                      AppButton(
                        label: widget.isEditing
                            ? 'Guardar cambios'
                            : 'Registrar cliente',
                        icon: widget.isEditing
                            ? Icons.save_outlined
                            : Icons.person_add_alt_1,
                        loading: viewModel.saving,
                        onPressed: viewModel.saving
                            ? null
                            : () => _submit(viewModel),
                      ),
                    ],
                  ),
                ),
              ),
            ),
    );
  }

  void _populate(ClientFormViewModel viewModel) {
    final client = viewModel.client;
    _selectedDocumentTypeId =
        client?.tipoDocumentoId ??
        viewModel.documentTypes.first.tipoDocumentoId;
    _nameController.text = client?.nombre ?? '';
    _lastNameController.text = client?.apellido ?? '';
    _documentController.text = client?.numeroDocumento ?? '';
    _emailController.text = client?.email ?? '';
    _phoneController.text = client?.telefono ?? '';
    _addressController.text = client?.direccion ?? '';
    _populated = true;
  }

  Future<void> _submit(ClientFormViewModel viewModel) async {
    if (!_formKey.currentState!.validate()) return;
    FocusScope.of(context).unfocus();

    final current = viewModel.client;
    final client = Client(
      clienteId: current?.clienteId ?? 0,
      personaId: current?.personaId ?? 0,
      nombre: _nameController.text.trim(),
      apellido: _lastNameController.text.trim(),
      tipoDocumentoId: _selectedDocumentTypeId!,
      tipoDocumentoNombre: _selectedDocumentType(
        viewModel.documentTypes,
      )?.nombre,
      numeroDocumento: _documentController.text.trim(),
      email: _emailController.text.trim(),
      telefono: _phoneController.text.trim(),
      direccion: _addressController.text.trim(),
    );

    final saved = await viewModel.save(client);
    if (!mounted) return;
    if (!saved) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo guardar el cliente.',
      );
      return;
    }

    AppFeedback.showSuccess(
      context,
      widget.isEditing
          ? 'Cliente actualizado correctamente.'
          : 'Cliente registrado correctamente.',
    );
    context.pop(true);
  }

  String? _requiredText(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'Este campo es obligatorio.';
    }
    if (value.trim().length < 2) {
      return 'Ingresa al menos 2 caracteres.';
    }
    return null;
  }

  String _documentLabel(List<DocumentType> types) {
    final type = _selectedDocumentType(types);
    return type == null
        ? 'Número de documento *'
        : 'Número de ${type.nombre} *';
  }

  String? _validateDocument(String? value, List<DocumentType> types) {
    final document = value?.trim() ?? '';
    if (document.isEmpty) {
      return 'Ingresa el número de documento.';
    }
    if (!RegExp(r'^\d+$').hasMatch(document)) {
      return 'El documento solo debe contener dígitos.';
    }
    final length = _selectedDocumentType(types)?.longitud ?? 0;
    if (length > 0 && document.length != length) {
      return 'Debe tener exactamente $length dígitos.';
    }
    return null;
  }

  String? _validatePhone(String? value) {
    final phone = value?.trim() ?? '';
    if (phone.isEmpty) {
      return 'Ingresa el teléfono del cliente.';
    }
    if (phone.length != 9 || !phone.startsWith('9')) {
      return 'Ingresa un celular válido de 9 dígitos.';
    }
    return null;
  }

  String? _validateEmail(String? value) {
    final email = value?.trim() ?? '';
    if (email.isEmpty) {
      return 'Ingresa el correo electrónico del cliente.';
    }
    if (!RegExp(r'^[^\s@]+@[^\s@]+\.[^\s@]+$').hasMatch(email)) {
      return 'Ingresa un correo electrónico válido.';
    }
    return null;
  }

  String? _validateAddress(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'Ingresa la dirección del cliente.';
    }
    return null;
  }

  DocumentType? _selectedDocumentType(List<DocumentType> types) {
    for (final type in types) {
      if (type.tipoDocumentoId == _selectedDocumentTypeId) {
        return type;
      }
    }
    return null;
  }

  int? _selectedDocumentLength(List<DocumentType> types) {
    final length = _selectedDocumentType(types)?.longitud ?? 0;
    return length > 0 ? length : null;
  }
}

class _FormHeader extends StatelessWidget {
  const _FormHeader({required this.isEditing});

  final bool isEditing;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primaryContainer,
        borderRadius: BorderRadius.circular(24),
      ),
      child: Row(
        children: [
          CircleAvatar(
            radius: 26,
            backgroundColor: Colors.white,
            child: Icon(
              isEditing
                  ? Icons.manage_accounts_outlined
                  : Icons.person_add_alt_1,
              color: Theme.of(context).colorScheme.primary,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  isEditing ? 'Actualiza los datos' : 'Registra un cliente',
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 3),
                Text(
                  isEditing
                      ? 'Conserva la información comercial al día.'
                      : 'Los campos con * son obligatorios.',
                ),
              ],
            ),
          ),
        ],
      ),
    );
  }
}

class _InlineError extends StatelessWidget {
  const _InlineError({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        color: Colors.red.shade50,
        borderRadius: BorderRadius.circular(16),
      ),
      child: Row(
        children: [
          Icon(Icons.error_outline, color: Colors.red.shade700),
          const SizedBox(width: 10),
          Expanded(
            child: Text(
              message,
              style: TextStyle(
                color: Colors.red.shade800,
                fontWeight: FontWeight.w700,
              ),
            ),
          ),
        ],
      ),
    );
  }
}

class _FormError extends StatelessWidget {
  const _FormError({required this.message, required this.onRetry});

  final String message;
  final VoidCallback onRetry;

  @override
  Widget build(BuildContext context) {
    return Column(
      mainAxisAlignment: MainAxisAlignment.center,
      children: [
        EmptyState(
          title: 'No se pudo abrir el formulario',
          message: message,
          icon: Icons.cloud_off_outlined,
        ),
        FilledButton.icon(
          onPressed: onRetry,
          icon: const Icon(Icons.refresh),
          label: const Text('Reintentar'),
        ),
      ],
    );
  }
}
