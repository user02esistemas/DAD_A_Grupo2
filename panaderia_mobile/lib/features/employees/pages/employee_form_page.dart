import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/app_text_field.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../clients/models/document_type.dart';
import '../models/employee.dart';
import '../models/position.dart';
import '../viewmodels/employee_form_view_model.dart';

class EmployeeFormPage extends StatefulWidget {
  const EmployeeFormPage({super.key, this.employeeId});

  final int? employeeId;

  bool get isEditing => employeeId != null;

  @override
  State<EmployeeFormPage> createState() => _EmployeeFormPageState();
}

class _EmployeeFormPageState extends State<EmployeeFormPage> {
  final _formKey = GlobalKey<FormState>();
  final _nameController = TextEditingController();
  final _lastNameController = TextEditingController();
  final _documentController = TextEditingController();
  final _birthDateController = TextEditingController();
  final _emailController = TextEditingController();
  final _phoneController = TextEditingController();
  final _addressController = TextEditingController();
  final _startDateController = TextEditingController();
  final _endDateController = TextEditingController();
  final _salaryController = TextEditingController();

  bool _populated = false;
  int? _documentTypeId;
  int? _positionId;

  @override
  void dispose() {
    _nameController.dispose();
    _lastNameController.dispose();
    _documentController.dispose();
    _birthDateController.dispose();
    _emailController.dispose();
    _phoneController.dispose();
    _addressController.dispose();
    _startDateController.dispose();
    _endDateController.dispose();
    _salaryController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<EmployeeFormViewModel>();
    if (!_populated &&
        !viewModel.loading &&
        viewModel.error == null &&
        viewModel.documentTypes.isNotEmpty &&
        viewModel.positions.isNotEmpty) {
      _populate(viewModel);
    }

    return Scaffold(
      appBar: AppBar(
        title: Text(
          widget.isEditing ? 'Editar trabajador' : 'Nuevo trabajador',
        ),
      ),
      body: viewModel.loading
          ? const LoadingView(message: 'Preparando formulario...')
          : viewModel.error != null && !_populated
          ? _FormError(
              message: viewModel.error!,
              onRetry: () => viewModel.load(employeeId: widget.employeeId),
            )
          : SafeArea(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
                child: Form(
                  key: _formKey,
                  autovalidateMode: AutovalidateMode.onUserInteraction,
                  child: Column(
                    children: [
                      _FormHeader(isEditing: widget.isEditing),
                      const SizedBox(height: 18),
                      _FormSection(
                        title: 'Datos personales',
                        description:
                            'Identificación y fecha de nacimiento del trabajador.',
                        icon: Icons.person_outline,
                        children: [
                          AppTextField(
                            controller: _nameController,
                            label: 'Nombres *',
                            icon: Icons.person_outline,
                            maxLength: 50,
                            textCapitalization: TextCapitalization.words,
                            textInputAction: TextInputAction.next,
                            validator: (value) =>
                                _requiredName(value, 'nombre'),
                          ),
                          const SizedBox(height: 8),
                          AppTextField(
                            controller: _lastNameController,
                            label: 'Apellidos *',
                            icon: Icons.badge_outlined,
                            maxLength: 50,
                            textCapitalization: TextCapitalization.words,
                            textInputAction: TextInputAction.next,
                            validator: (value) =>
                                _requiredName(value, 'apellido'),
                          ),
                          const SizedBox(height: 8),
                          _CatalogDropdown<DocumentType>(
                            label: 'Tipo de documento *',
                            icon: Icons.assignment_ind_outlined,
                            value: _selectedDocumentType(
                              viewModel.documentTypes,
                            ),
                            items: viewModel.documentTypes,
                            itemLabel: (item) => item.nombre,
                            enabled: !viewModel.saving,
                            onChanged: (item) {
                              setState(() {
                                _documentTypeId = item?.tipoDocumentoId;
                                _documentController.clear();
                              });
                            },
                          ),
                          const SizedBox(height: 14),
                          AppTextField(
                            controller: _documentController,
                            label: _documentLabel(viewModel.documentTypes),
                            icon: Icons.numbers,
                            keyboardType: TextInputType.number,
                            textInputAction: TextInputAction.next,
                            maxLength: _documentMaxLength(
                              viewModel.documentTypes,
                            ),
                            inputFormatters: [
                              FilteringTextInputFormatter.digitsOnly,
                            ],
                            validator: (value) => _validateDocument(
                              value,
                              viewModel.documentTypes,
                            ),
                          ),
                          const SizedBox(height: 8),
                          _DateField(
                            controller: _birthDateController,
                            label: 'Fecha de nacimiento *',
                            icon: Icons.cake_outlined,
                            firstDate: DateTime(1900),
                            lastDate: DateTime.now(),
                            validator: _validateBirthDate,
                          ),
                        ],
                      ),
                      const SizedBox(height: 16),
                      _FormSection(
                        title: 'Contacto',
                        description:
                            'Información opcional para comunicación y ubicación.',
                        icon: Icons.contact_phone_outlined,
                        children: [
                          AppTextField(
                            controller: _phoneController,
                            label: 'Teléfono',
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
                            label: 'Correo electrónico',
                            icon: Icons.email_outlined,
                            keyboardType: TextInputType.emailAddress,
                            textInputAction: TextInputAction.next,
                            maxLength: 100,
                            autofillHints: const [AutofillHints.email],
                            validator: _validateEmail,
                          ),
                          const SizedBox(height: 8),
                          AppTextField(
                            controller: _addressController,
                            label: 'Dirección',
                            icon: Icons.location_on_outlined,
                            keyboardType: TextInputType.streetAddress,
                            textCapitalization: TextCapitalization.sentences,
                            maxLength: 120,
                            maxLines: 3,
                          ),
                        ],
                      ),
                      const SizedBox(height: 16),
                      _FormSection(
                        title: 'Información laboral',
                        description:
                            'Cargo, vigencia y remuneración de la relación laboral.',
                        icon: Icons.work_outline,
                        children: [
                          _CatalogDropdown<Position>(
                            label: 'Cargo *',
                            icon: Icons.work_outline,
                            value: _selectedPosition(viewModel.positions),
                            items: viewModel.positions,
                            itemLabel: (item) => item.nombre,
                            enabled: !viewModel.saving,
                            onChanged: (item) =>
                                setState(() => _positionId = item?.cargoId),
                          ),
                          const SizedBox(height: 14),
                          _DateField(
                            controller: _startDateController,
                            label: 'Fecha de inicio *',
                            icon: Icons.event_available_outlined,
                            firstDate: DateTime(1950),
                            lastDate: DateTime(DateTime.now().year + 10),
                            validator: (value) => _requiredDate(
                              value,
                              'Selecciona la fecha de inicio.',
                            ),
                            onSelected: () => _formKey.currentState?.validate(),
                          ),
                          const SizedBox(height: 14),
                          _DateField(
                            controller: _endDateController,
                            label: 'Fecha de finalización',
                            icon: Icons.event_busy_outlined,
                            firstDate:
                                _parseDate(_startDateController.text) ??
                                DateTime(1950),
                            lastDate: DateTime(DateTime.now().year + 20),
                            validator: _validateEndDate,
                          ),
                          const SizedBox(height: 14),
                          AppTextField(
                            controller: _salaryController,
                            label: 'Salario (S/) *',
                            icon: Icons.payments_outlined,
                            keyboardType: const TextInputType.numberWithOptions(
                              decimal: true,
                            ),
                            inputFormatters: [
                              FilteringTextInputFormatter.allow(
                                RegExp(r'^\d{0,8}([\.,]\d{0,2})?$'),
                              ),
                            ],
                            validator: _validateSalary,
                          ),
                        ],
                      ),
                      if (viewModel.error != null) ...[
                        const SizedBox(height: 14),
                        _InlineError(message: viewModel.error!),
                      ],
                      const SizedBox(height: 22),
                      AppButton(
                        label: widget.isEditing
                            ? 'Guardar cambios'
                            : 'Registrar trabajador',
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

  void _populate(EmployeeFormViewModel viewModel) {
    final employee = viewModel.employee;
    _documentTypeId =
        employee?.tipoDocumentoId ??
        viewModel.documentTypes.first.tipoDocumentoId;
    _positionId = employee?.cargoId ?? viewModel.positions.first.cargoId;
    _nameController.text = employee?.nombre ?? '';
    _lastNameController.text = employee?.apellido ?? '';
    _documentController.text = employee?.numeroDocumento ?? '';
    _birthDateController.text = employee == null
        ? ''
        : Employee.formatDate(employee.fechaNacimiento);
    _emailController.text = employee?.email ?? '';
    _phoneController.text = employee?.telefono ?? '';
    _addressController.text = employee?.direccion ?? '';
    _startDateController.text = Employee.formatDate(
      employee?.fechaInicio ?? DateTime.now(),
    );
    _endDateController.text = employee?.fechaFin == null
        ? ''
        : Employee.formatDate(employee!.fechaFin!);
    _salaryController.text = employee?.salario.toStringAsFixed(2) ?? '';
    _populated = true;
  }

  Future<void> _submit(EmployeeFormViewModel viewModel) async {
    if (!_formKey.currentState!.validate()) {
      AppFeedback.showError(
        context,
        'Revisa los campos obligatorios o inválidos antes de guardar.',
      );
      return;
    }
    FocusScope.of(context).unfocus();
    final current = viewModel.employee;
    final employee = Employee(
      trabajadorId: current?.trabajadorId ?? 0,
      personaId: current?.personaId ?? 0,
      nombre: _nameController.text.trim(),
      apellido: _lastNameController.text.trim(),
      tipoDocumentoId: _documentTypeId!,
      tipoDocumentoNombre: _selectedDocumentType(
        viewModel.documentTypes,
      )?.nombre,
      numeroDocumento: _documentController.text.trim(),
      email: _emailController.text.trim(),
      telefono: _phoneController.text.trim(),
      direccion: _addressController.text.trim(),
      fechaNacimiento: _parseDate(_birthDateController.text)!,
      cargoId: _positionId!,
      cargoNombre: _selectedPosition(viewModel.positions)?.nombre,
      fechaInicio: _parseDate(_startDateController.text)!,
      fechaFin: _parseDate(_endDateController.text),
      salario: _parseNumber(_salaryController.text)!,
      deletedAt: current?.deletedAt,
    );
    final saved = await viewModel.save(employee);
    if (!mounted) return;
    if (!saved) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo guardar el trabajador.',
      );
      return;
    }
    AppFeedback.showSuccess(
      context,
      widget.isEditing
          ? 'Trabajador actualizado correctamente.'
          : 'Trabajador registrado correctamente.',
    );
    context.pop(true);
  }

  String? _requiredName(String? value, String field) {
    final text = value?.trim() ?? '';
    if (text.isEmpty) return 'Ingresa el $field del trabajador.';
    if (text.length < 2) return 'Ingresa al menos 2 caracteres.';
    return null;
  }

  String? _validateDocument(String? value, List<DocumentType> types) {
    final document = value?.trim() ?? '';
    if (document.isEmpty) return 'Ingresa el número de documento.';
    if (!RegExp(r'^\d+$').hasMatch(document)) {
      return 'El documento sólo debe contener dígitos.';
    }
    final length = _expectedDocumentLength(types);
    if (length > 0 && document.length != length) {
      return 'Debe tener exactamente $length dígitos.';
    }
    return null;
  }

  String? _validateBirthDate(String? value) {
    final date = _parseDate(value ?? '');
    if (date == null) return 'Selecciona la fecha de nacimiento.';
    final today = DateTime.now();
    final adultDate = DateTime(date.year + 18, date.month, date.day);
    if (adultDate.isAfter(DateTime(today.year, today.month, today.day))) {
      return 'El trabajador debe tener al menos 18 años.';
    }
    return null;
  }

  String? _requiredDate(String? value, String message) {
    return _parseDate(value ?? '') == null ? message : null;
  }

  String? _validateEndDate(String? value) {
    final text = value?.trim() ?? '';
    if (text.isEmpty) return null;
    final endDate = _parseDate(text);
    final startDate = _parseDate(_startDateController.text);
    if (endDate == null) return 'Selecciona una fecha válida.';
    if (startDate != null && endDate.isBefore(startDate)) {
      return 'La fecha final no puede ser anterior a la inicial.';
    }
    return null;
  }

  String? _validateSalary(String? value) {
    final salary = _parseNumber(value ?? '');
    if (salary == null) return 'Ingresa el salario.';
    if (salary < 0) return 'El salario no puede ser negativo.';
    if (salary > 99999999.99) return 'El salario supera el límite permitido.';
    return null;
  }

  String? _validatePhone(String? value) {
    final phone = value?.trim() ?? '';
    if (phone.isEmpty) return null;
    if (!RegExp(r'^9\d{8}$').hasMatch(phone)) {
      return 'Debe tener 9 dígitos y comenzar con 9.';
    }
    return null;
  }

  String? _validateEmail(String? value) {
    final email = value?.trim() ?? '';
    if (email.isEmpty) return null;
    if (!RegExp(r'^[^\s@]+@[^\s@]+\.[^\s@]+$').hasMatch(email)) {
      return 'Ingresa un correo electrónico válido.';
    }
    return null;
  }

  DocumentType? _selectedDocumentType(List<DocumentType> types) {
    for (final type in types) {
      if (type.tipoDocumentoId == _documentTypeId) return type;
    }
    return null;
  }

  Position? _selectedPosition(List<Position> positions) {
    for (final position in positions) {
      if (position.cargoId == _positionId) return position;
    }
    return null;
  }

  int _expectedDocumentLength(List<DocumentType> types) {
    return _selectedDocumentType(types)?.longitud ?? 0;
  }

  int _documentMaxLength(List<DocumentType> types) {
    final length = _expectedDocumentLength(types);
    return length > 0 ? length : 20;
  }

  String _documentLabel(List<DocumentType> types) {
    final type = _selectedDocumentType(types);
    return type == null
        ? 'Número de documento *'
        : 'Número de ${type.nombre} *';
  }

  DateTime? _parseDate(String value) => DateTime.tryParse(value.trim());

  double? _parseNumber(String value) {
    return double.tryParse(value.trim().replaceAll(',', '.'));
  }
}

class _DateField extends StatelessWidget {
  const _DateField({
    required this.controller,
    required this.label,
    required this.icon,
    required this.firstDate,
    required this.lastDate,
    required this.validator,
    this.onSelected,
  });

  final TextEditingController controller;
  final String label;
  final IconData icon;
  final DateTime firstDate;
  final DateTime lastDate;
  final FormFieldValidator<String> validator;
  final VoidCallback? onSelected;

  @override
  Widget build(BuildContext context) {
    return TextFormField(
      controller: controller,
      readOnly: true,
      validator: validator,
      decoration: InputDecoration(
        labelText: label,
        prefixIcon: Icon(icon),
        suffixIcon: controller.text.isEmpty
            ? const Icon(Icons.calendar_month_outlined)
            : IconButton(
                tooltip: 'Limpiar fecha',
                onPressed: () {
                  controller.clear();
                  Form.of(context).validate();
                },
                icon: const Icon(Icons.close),
              ),
      ),
      onTap: () async {
        final current = DateTime.tryParse(controller.text);
        var initial = current ?? DateTime.now();
        if (initial.isBefore(firstDate)) initial = firstDate;
        if (initial.isAfter(lastDate)) initial = lastDate;
        final selected = await showDatePicker(
          context: context,
          initialDate: initial,
          firstDate: firstDate,
          lastDate: lastDate,
        );
        if (selected == null || !context.mounted) return;
        controller.text = Employee.formatDate(selected);
        onSelected?.call();
        Form.of(context).validate();
      },
    );
  }
}

class _CatalogDropdown<T> extends StatelessWidget {
  const _CatalogDropdown({
    required this.label,
    required this.icon,
    required this.value,
    required this.items,
    required this.itemLabel,
    required this.enabled,
    required this.onChanged,
  });

  final String label;
  final IconData icon;
  final T? value;
  final List<T> items;
  final String Function(T item) itemLabel;
  final bool enabled;
  final ValueChanged<T?> onChanged;

  @override
  Widget build(BuildContext context) {
    return DropdownButtonFormField<T>(
      initialValue: value,
      isExpanded: true,
      decoration: InputDecoration(labelText: label, prefixIcon: Icon(icon)),
      items: items
          .map(
            (item) => DropdownMenuItem<T>(
              value: item,
              child: Text(itemLabel(item), overflow: TextOverflow.ellipsis),
            ),
          )
          .toList(),
      onChanged: enabled ? onChanged : null,
      validator: (value) => value == null ? 'Selecciona una opción.' : null,
    );
  }
}

class _FormSection extends StatelessWidget {
  const _FormSection({
    required this.title,
    required this.description,
    required this.icon,
    required this.children,
  });

  final String title;
  final String description;
  final IconData icon;
  final List<Widget> children;

  @override
  Widget build(BuildContext context) {
    final colors = Theme.of(context).colorScheme;
    return Card(
      margin: EdgeInsets.zero,
      child: Padding(
        padding: const EdgeInsets.all(18),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Container(
                  height: 42,
                  width: 42,
                  decoration: BoxDecoration(
                    color: colors.primaryContainer,
                    borderRadius: BorderRadius.circular(14),
                  ),
                  child: Icon(icon, color: colors.primary),
                ),
                const SizedBox(width: 12),
                Expanded(
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        title,
                        style: Theme.of(context).textTheme.titleMedium
                            ?.copyWith(fontWeight: FontWeight.w900),
                      ),
                      const SizedBox(height: 3),
                      Text(
                        description,
                        style: Theme.of(context).textTheme.bodySmall,
                      ),
                    ],
                  ),
                ),
              ],
            ),
            const SizedBox(height: 18),
            ...children,
          ],
        ),
      ),
    );
  }
}

class _FormHeader extends StatelessWidget {
  const _FormHeader({required this.isEditing});

  final bool isEditing;

  @override
  Widget build(BuildContext context) {
    return Container(
      width: double.infinity,
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        color: Theme.of(context).colorScheme.primaryContainer,
        borderRadius: BorderRadius.circular(24),
      ),
      child: Row(
        children: [
          const CircleAvatar(
            radius: 27,
            backgroundColor: Colors.white,
            child: Icon(Icons.badge_outlined),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  isEditing ? 'Actualiza al trabajador' : 'Registra al equipo',
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 3),
                const Text('Los campos con * son obligatorios.'),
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
      child: Text(
        message,
        style: TextStyle(
          color: Colors.red.shade800,
          fontWeight: FontWeight.w700,
        ),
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
