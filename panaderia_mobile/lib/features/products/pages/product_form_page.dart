import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:go_router/go_router.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';

import '../../../core/config/environment.dart';
import '../../../core/widgets/app_button.dart';
import '../../../core/widgets/app_feedback.dart';
import '../../../core/widgets/app_text_field.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../models/product.dart';
import '../models/product_option.dart';
import '../models/product_price.dart';
import '../viewmodels/product_form_view_model.dart';

class ProductFormPage extends StatefulWidget {
  const ProductFormPage({super.key, this.productId});

  final int? productId;

  bool get isEditing => productId != null;

  @override
  State<ProductFormPage> createState() => _ProductFormPageState();
}

class _ProductFormPageState extends State<ProductFormPage> {
  final _formKey = GlobalKey<FormState>();
  final _imagePicker = ImagePicker();
  final _nameController = TextEditingController();
  final _descriptionController = TextEditingController();
  final _stockController = TextEditingController();
  final _minimumController = TextEditingController();
  final _measureController = TextEditingController();
  final _photoController = TextEditingController();
  final List<_PriceRowData> _priceRows = <_PriceRowData>[];

  bool _populated = false;
  XFile? _selectedImage;
  int? _categoryId;
  int? _unitId;

  @override
  void dispose() {
    _nameController.dispose();
    _descriptionController.dispose();
    _stockController.dispose();
    _minimumController.dispose();
    _measureController.dispose();
    _photoController.dispose();
    for (final row in _priceRows) {
      row.dispose();
    }
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<ProductFormViewModel>();
    if (!_populated &&
        !viewModel.loading &&
        viewModel.error == null &&
        viewModel.categories.isNotEmpty &&
        viewModel.units.isNotEmpty) {
      _populate(viewModel);
    }

    return Scaffold(
      appBar: AppBar(
        title: Text(widget.isEditing ? 'Editar producto' : 'Nuevo producto'),
      ),
      body: viewModel.loading
          ? const LoadingView(message: 'Preparando producto...')
          : viewModel.error != null && !_populated
          ? _FormError(
              message: viewModel.error!,
              onRetry: () => viewModel.load(productId: widget.productId),
            )
          : SafeArea(
              child: SingleChildScrollView(
                padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
                child: Form(
                  key: _formKey,
                  autovalidateMode: AutovalidateMode.onUserInteraction,
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      _ProductFormHeader(isEditing: widget.isEditing),
                      const SizedBox(height: 22),
                      Text(
                        'Información principal',
                        style: Theme.of(context).textTheme.titleLarge?.copyWith(
                          fontWeight: FontWeight.w900,
                        ),
                      ),
                      const SizedBox(height: 12),
                      AppTextField(
                        controller: _nameController,
                        label: 'Nombre del producto *',
                        icon: Icons.bakery_dining_outlined,
                        textCapitalization: TextCapitalization.sentences,
                        textInputAction: TextInputAction.next,
                        maxLength: 100,
                        validator: _requiredName,
                      ),
                      const SizedBox(height: 8),
                      AppTextField(
                        controller: _descriptionController,
                        label: 'Descripción *',
                        icon: Icons.notes_outlined,
                        textCapitalization: TextCapitalization.sentences,
                        maxLength: 255,
                        maxLines: 3,
                        validator: _requiredDescription,
                      ),
                      const SizedBox(height: 8),
                      _OptionDropdown(
                        label: 'Categoría *',
                        icon: Icons.category_outlined,
                        value: _categoryId,
                        options: viewModel.categories,
                        enabled: !viewModel.saving,
                        onChanged: (value) =>
                            setState(() => _categoryId = value),
                      ),
                      const SizedBox(height: 22),
                      _FormSection(
                        icon: Icons.straighten_outlined,
                        title: 'Presentación y medida',
                        description:
                            'Define cómo se presenta y cuantifica el producto.',
                        children: [
                          _OptionDropdown(
                            label: 'Unidad de medida *',
                            icon: Icons.straighten_outlined,
                            value: _unitId,
                            options: viewModel.units,
                            enabled: !viewModel.saving,
                            onChanged: (value) =>
                                setState(() => _unitId = value),
                          ),
                          const SizedBox(height: 14),
                          AppTextField(
                            controller: _measureController,
                            label: 'Medida o contenido *',
                            icon: Icons.scale_outlined,
                            keyboardType: const TextInputType.numberWithOptions(
                              decimal: true,
                            ),
                            textInputAction: TextInputAction.next,
                            inputFormatters: [
                              FilteringTextInputFormatter.allow(
                                RegExp(r'^\d*[\.,]?\d{0,2}$'),
                              ),
                            ],
                            validator: _requiredPositiveDecimal,
                          ),
                        ],
                      ),
                      const SizedBox(height: 18),
                      _FormSection(
                        icon: Icons.inventory_2_outlined,
                        title: 'Control de inventario',
                        description:
                            'Indica la existencia y la cantidad mínima de venta.',
                        children: [
                          LayoutBuilder(
                            builder: (context, constraints) {
                              final fields = [
                                AppTextField(
                                  controller: _stockController,
                                  label: 'Stock disponible *',
                                  icon: Icons.inventory_2_outlined,
                                  keyboardType: TextInputType.number,
                                  textInputAction: TextInputAction.next,
                                  inputFormatters: [
                                    FilteringTextInputFormatter.digitsOnly,
                                  ],
                                  validator: _nonNegativeInteger,
                                ),
                                AppTextField(
                                  controller: _minimumController,
                                  label: 'Venta mínima *',
                                  icon: Icons.shopping_basket_outlined,
                                  keyboardType: TextInputType.number,
                                  textInputAction: TextInputAction.next,
                                  inputFormatters: [
                                    FilteringTextInputFormatter.digitsOnly,
                                  ],
                                  validator: _positiveInteger,
                                ),
                              ];
                              if (constraints.maxWidth >= 430) {
                                return Row(
                                  crossAxisAlignment: CrossAxisAlignment.start,
                                  children: [
                                    Expanded(child: fields[0]),
                                    const SizedBox(width: 12),
                                    Expanded(child: fields[1]),
                                  ],
                                );
                              }
                              return Column(
                                children: [
                                  fields[0],
                                  const SizedBox(height: 14),
                                  fields[1],
                                ],
                              );
                            },
                          ),
                        ],
                      ),
                      const SizedBox(height: 18),
                      _PriceSection(
                        rows: _priceRows,
                        priceTypes: viewModel.priceTypes,
                        enabled: !viewModel.saving,
                        onAdd: () => _addPrice(viewModel.priceTypes),
                        onTypeChanged: (row, value) {
                          setState(() => row.nombreId = value);
                        },
                        onRemove: _removePrice,
                        availableTypes: _availablePriceTypes,
                      ),
                      const SizedBox(height: 18),
                      _ImagePickerSection(
                        selectedImage: _selectedImage,
                        currentReference: _photoController.text,
                        enabled: !viewModel.saving,
                        onSelect: _pickImage,
                        onRemove: _photoController.text.isNotEmpty
                            ? _removeImage
                            : null,
                      ),
                      if (viewModel.error != null) ...[
                        const SizedBox(height: 16),
                        _InlineError(message: viewModel.error!),
                      ],
                      const SizedBox(height: 24),
                      AppButton(
                        label: widget.isEditing
                            ? 'Guardar cambios'
                            : 'Registrar producto',
                        icon: widget.isEditing
                            ? Icons.save_outlined
                            : Icons.add_business_outlined,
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

  void _populate(ProductFormViewModel viewModel) {
    final product = viewModel.product;
    _categoryId = product?.categoriaId ?? viewModel.categories.first.id;
    _unitId = product?.unidadMedidaId ?? viewModel.units.first.id;
    _nameController.text = product?.nombre ?? '';
    _descriptionController.text = product?.descripcion ?? '';
    _stockController.text = '${product?.stock ?? 0}';
    _minimumController.text = '${product?.unidadVentaMinima ?? 1}';
    _measureController.text = product?.medida?.toString() ?? '';
    _photoController.text = product?.foto ?? '';
    for (final price in product?.precios ?? const <ProductPrice>[]) {
      _priceRows.add(
        _PriceRowData(
          precioId: price.precioId,
          nombreId: _resolvePriceTypeId(price, viewModel.priceTypes),
          amount: _formatPrice(price.precio),
        ),
      );
    }
    _populated = true;
  }

  int? _resolvePriceTypeId(ProductPrice price, List<ProductOption> priceTypes) {
    if (price.nombreId > 0 &&
        priceTypes.any((option) => option.id == price.nombreId)) {
      return price.nombreId;
    }
    final normalizedName = price.nombrePrecio.trim().toLowerCase();
    for (final option in priceTypes) {
      if (option.label.trim().toLowerCase() == normalizedName) {
        return option.id;
      }
    }
    return null;
  }

  String _formatPrice(double value) {
    final fixed = value.toStringAsFixed(2);
    return fixed.endsWith('.00') ? fixed.substring(0, fixed.length - 3) : fixed;
  }

  void _addPrice(List<ProductOption> priceTypes) {
    if (_availablePriceTypes(null, priceTypes).isEmpty) {
      AppFeedback.showError(
        context,
        'Todos los tipos de precio disponibles ya fueron agregados.',
      );
      return;
    }
    setState(() => _priceRows.add(_PriceRowData()));
  }

  void _removePrice(_PriceRowData row) {
    setState(() => _priceRows.remove(row));
    row.dispose();
  }

  List<ProductOption> _availablePriceTypes(
    _PriceRowData? currentRow,
    List<ProductOption> priceTypes,
  ) {
    final usedIds = _priceRows
        .where((row) => !identical(row, currentRow))
        .map((row) => row.nombreId)
        .whereType<int>()
        .toSet();
    return priceTypes
        .where((priceType) => !usedIds.contains(priceType.id))
        .toList();
  }

  Future<void> _pickImage() async {
    try {
      final image = await _imagePicker.pickImage(
        source: ImageSource.gallery,
        imageQuality: 85,
        maxWidth: 1600,
      );
      if (image == null || !mounted) return;
      setState(() {
        _selectedImage = image;
        _photoController.text = image.path;
      });
    } on PlatformException catch (error) {
      if (!mounted) return;
      final message = error.code == 'photo_access_denied'
          ? 'Permite el acceso a tus fotos para seleccionar una imagen.'
          : 'No se pudo abrir la galería del dispositivo.';
      AppFeedback.showError(context, message);
    } catch (_) {
      if (!mounted) return;
      AppFeedback.showError(
        context,
        'No se pudo seleccionar la imagen. Inténtalo nuevamente.',
      );
    }
  }

  void _removeImage() {
    setState(() {
      _selectedImage = null;
      _photoController.clear();
    });
  }

  Future<void> _submit(ProductFormViewModel viewModel) async {
    if (!_formKey.currentState!.validate()) {
      AppFeedback.showError(
        context,
        'Revisa los campos incompletos o inválidos antes de guardar.',
      );
      return;
    }
    final prices = _buildPrices(viewModel.priceTypes);
    if (prices == null) return;
    FocusScope.of(context).unfocus();

    final current = viewModel.product;
    final product = Product(
      productoId: current?.productoId ?? 0,
      nombre: _nameController.text.trim(),
      descripcion: _descriptionController.text.trim(),
      categoriaId: _categoryId,
      categoriaNombre: _optionLabel(viewModel.categories, _categoryId),
      unidadMedidaId: _unitId,
      unidadMedidaNombre: _optionLabel(viewModel.units, _unitId),
      unidadVentaMinima: int.parse(_minimumController.text),
      medida: _parseDecimal(_measureController.text),
      foto: _photoController.text.trim(),
      stock: int.parse(_stockController.text),
      precios: current?.precios ?? const [],
    );

    final saved = await viewModel.save(product, prices);
    if (!mounted) return;
    if (!saved) {
      AppFeedback.showError(
        context,
        viewModel.error ?? 'No se pudo guardar el producto.',
      );
      return;
    }
    AppFeedback.showSuccess(
      context,
      widget.isEditing
          ? 'Producto actualizado correctamente.'
          : 'Producto registrado correctamente.',
    );
    context.pop(true);
  }

  List<ProductPrice>? _buildPrices(List<ProductOption> priceTypes) {
    if (_priceRows.isEmpty) {
      AppFeedback.showError(
        context,
        'Debes registrar al menos un precio para guardar el producto.',
      );
      return null;
    }
    final selectedIds = <int>{};
    final prices = <ProductPrice>[];
    for (final row in _priceRows) {
      final typeId = row.nombreId;
      final value = _parseDecimal(row.amountController.text);
      if (typeId == null || value == null) {
        AppFeedback.showError(
          context,
          'Completa el tipo y el valor de todos los precios.',
        );
        return null;
      }
      if (value <= 0) {
        AppFeedback.showError(
          context,
          'Todos los precios deben ser mayores que cero.',
        );
        return null;
      }
      if (!selectedIds.add(typeId)) {
        AppFeedback.showError(
          context,
          'Cada tipo de precio sólo puede agregarse una vez.',
        );
        return null;
      }
      prices.add(
        ProductPrice(
          precioId: row.precioId,
          productoId: widget.productId ?? 0,
          nombreId: typeId,
          nombrePrecio: _optionLabel(priceTypes, typeId) ?? '',
          precio: value,
        ),
      );
    }
    return prices;
  }

  String? _requiredName(String? value) {
    final text = value?.trim() ?? '';
    if (text.isEmpty) return 'Ingresa el nombre del producto.';
    if (text.length < 2) return 'El nombre debe tener al menos 2 caracteres.';
    return null;
  }

  String? _requiredDescription(String? value) {
    if (value == null || value.trim().isEmpty) {
      return 'Ingresa la descripción del producto.';
    }
    return null;
  }

  String? _nonNegativeInteger(String? value) {
    final number = int.tryParse(value ?? '');
    if (number == null) return 'Campo obligatorio.';
    if (number < 0) return 'No puede ser negativo.';
    return null;
  }

  String? _positiveInteger(String? value) {
    final number = int.tryParse(value ?? '');
    if (number == null) return 'Campo obligatorio.';
    if (number <= 0) return 'Debe ser mayor que cero.';
    return null;
  }

  String? _requiredPositiveDecimal(String? value) {
    final text = value?.trim() ?? '';
    if (text.isEmpty) return 'Ingresa la medida o contenido.';
    final number = _parseDecimal(text);
    if (number == null || number <= 0) return 'Ingresa una medida válida.';
    return null;
  }

  double? _parseDecimal(String value) {
    return double.tryParse(value.trim().replaceAll(',', '.'));
  }

  String? _optionLabel(List<ProductOption> options, int? id) {
    for (final option in options) {
      if (option.id == id) return option.label;
    }
    return null;
  }
}

class _FormSection extends StatelessWidget {
  const _FormSection({
    required this.icon,
    required this.title,
    required this.description,
    required this.children,
  });

  final IconData icon;
  final String title;
  final String description;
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

class _PriceSection extends StatelessWidget {
  const _PriceSection({
    required this.rows,
    required this.priceTypes,
    required this.enabled,
    required this.onAdd,
    required this.onTypeChanged,
    required this.onRemove,
    required this.availableTypes,
  });

  final List<_PriceRowData> rows;
  final List<ProductOption> priceTypes;
  final bool enabled;
  final VoidCallback onAdd;
  final void Function(_PriceRowData row, int? value) onTypeChanged;
  final ValueChanged<_PriceRowData> onRemove;
  final List<ProductOption> Function(
    _PriceRowData? currentRow,
    List<ProductOption> priceTypes,
  )
  availableTypes;

  @override
  Widget build(BuildContext context) {
    final canAdd = availableTypes(null, priceTypes).isNotEmpty;
    return _FormSection(
      icon: Icons.payments_outlined,
      title: 'Precios',
      description:
          'Agrega cada modalidad una sola vez. Puedes dejar esta sección vacía.',
      children: [
        Align(
          alignment: Alignment.centerRight,
          child: FilledButton.tonalIcon(
            onPressed: enabled && canAdd ? onAdd : null,
            icon: const Icon(Icons.add),
            label: const Text('Agregar precio'),
          ),
        ),
        const SizedBox(height: 14),
        if (rows.isEmpty)
          Container(
            width: double.infinity,
            padding: const EdgeInsets.symmetric(horizontal: 16, vertical: 22),
            decoration: BoxDecoration(
              color: Theme.of(context).colorScheme.surfaceContainerHighest,
              borderRadius: BorderRadius.circular(16),
            ),
            child: const Column(
              children: [
                Icon(Icons.price_change_outlined, size: 34),
                SizedBox(height: 8),
                Text(
                  'Aún no hay precios registrados',
                  textAlign: TextAlign.center,
                ),
              ],
            ),
          )
        else
          ...List.generate(
            rows.length,
            (index) => Padding(
              padding: EdgeInsets.only(
                bottom: index == rows.length - 1 ? 0 : 12,
              ),
              child: _PriceRowCard(
                key: ObjectKey(rows[index]),
                number: index + 1,
                row: rows[index],
                options: availableTypes(rows[index], priceTypes),
                enabled: enabled,
                onTypeChanged: (value) => onTypeChanged(rows[index], value),
                onRemove: () => onRemove(rows[index]),
              ),
            ),
          ),
        if (!canAdd && rows.isNotEmpty) ...[
          const SizedBox(height: 12),
          Text(
            'Ya utilizaste todos los tipos de precio disponibles.',
            style: Theme.of(context).textTheme.bodySmall,
          ),
        ],
      ],
    );
  }
}

class _PriceRowCard extends StatelessWidget {
  const _PriceRowCard({
    super.key,
    required this.number,
    required this.row,
    required this.options,
    required this.enabled,
    required this.onTypeChanged,
    required this.onRemove,
  });

  final int number;
  final _PriceRowData row;
  final List<ProductOption> options;
  final bool enabled;
  final ValueChanged<int?> onTypeChanged;
  final VoidCallback onRemove;

  @override
  Widget build(BuildContext context) {
    return Container(
      padding: const EdgeInsets.all(14),
      decoration: BoxDecoration(
        border: Border.all(color: Theme.of(context).colorScheme.outlineVariant),
        borderRadius: BorderRadius.circular(18),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              Text(
                'Precio $number',
                style: const TextStyle(fontWeight: FontWeight.w900),
              ),
              const Spacer(),
              IconButton(
                tooltip: 'Quitar precio',
                onPressed: enabled ? onRemove : null,
                color: Colors.red.shade700,
                icon: const Icon(Icons.delete_outline),
              ),
            ],
          ),
          const SizedBox(height: 4),
          DropdownButtonFormField<int>(
            initialValue: row.nombreId,
            isExpanded: true,
            decoration: const InputDecoration(
              labelText: 'Tipo de precio *',
              prefixIcon: Icon(Icons.sell_outlined),
            ),
            items: options
                .map(
                  (option) => DropdownMenuItem<int>(
                    value: option.id,
                    child: Text(option.label, overflow: TextOverflow.ellipsis),
                  ),
                )
                .toList(),
            onChanged: enabled ? onTypeChanged : null,
            validator: (value) =>
                value == null ? 'Selecciona el tipo de precio.' : null,
          ),
          const SizedBox(height: 14),
          AppTextField(
            controller: row.amountController,
            label: 'Valor del precio (S/) *',
            icon: Icons.payments_outlined,
            keyboardType: const TextInputType.numberWithOptions(decimal: true),
            inputFormatters: [
              FilteringTextInputFormatter.allow(RegExp(r'^\d*[\.,]?\d{0,2}$')),
            ],
            validator: (value) {
              final normalized = value?.trim().replaceAll(',', '.') ?? '';
              final amount = double.tryParse(normalized);
              if (amount == null) return 'Ingresa el valor del precio.';
              if (amount <= 0) return 'El precio debe ser mayor que cero.';
              return null;
            },
          ),
        ],
      ),
    );
  }
}

class _PriceRowData {
  _PriceRowData({this.precioId = 0, this.nombreId, String amount = ''})
    : amountController = TextEditingController(text: amount);

  final int precioId;
  int? nombreId;
  final TextEditingController amountController;

  void dispose() => amountController.dispose();
}

class _ImagePickerSection extends StatelessWidget {
  const _ImagePickerSection({
    required this.selectedImage,
    required this.currentReference,
    required this.enabled,
    required this.onSelect,
    required this.onRemove,
  });

  final XFile? selectedImage;
  final String currentReference;
  final bool enabled;
  final VoidCallback onSelect;
  final VoidCallback? onRemove;

  @override
  Widget build(BuildContext context) {
    final hasImage =
        selectedImage != null || currentReference.trim().isNotEmpty;
    return _FormSection(
      icon: Icons.add_photo_alternate_outlined,
      title: 'Imagen del producto',
      description: 'Selecciona una fotografía clara desde tu galería.',
      children: [
        AnimatedSwitcher(
          duration: const Duration(milliseconds: 220),
          child: hasImage
              ? _ImagePreview(
                  key: ValueKey(selectedImage?.path ?? currentReference),
                  selectedImage: selectedImage,
                  currentReference: currentReference,
                )
              : Container(
                  key: const ValueKey('empty-image'),
                  height: 150,
                  width: double.infinity,
                  decoration: BoxDecoration(
                    color: Theme.of(
                      context,
                    ).colorScheme.surfaceContainerHighest,
                    borderRadius: BorderRadius.circular(18),
                  ),
                  child: const Column(
                    mainAxisAlignment: MainAxisAlignment.center,
                    children: [
                      Icon(Icons.photo_library_outlined, size: 42),
                      SizedBox(height: 8),
                      Text('Aún no seleccionaste una imagen'),
                    ],
                  ),
                ),
        ),
        const SizedBox(height: 14),
        Row(
          children: [
            Expanded(
              child: FilledButton.tonalIcon(
                onPressed: enabled ? onSelect : null,
                icon: const Icon(Icons.photo_library_outlined),
                label: Text(hasImage ? 'Cambiar imagen' : 'Seleccionar imagen'),
              ),
            ),
            if (hasImage) ...[
              const SizedBox(width: 10),
              IconButton.outlined(
                tooltip: 'Quitar imagen',
                onPressed: enabled ? onRemove : null,
                icon: const Icon(Icons.delete_outline),
              ),
            ],
          ],
        ),
        const SizedBox(height: 10),
        Text(
          'La referencia se enviará usando el campo de imagen existente.',
          style: Theme.of(context).textTheme.bodySmall,
        ),
      ],
    );
  }
}

class _ImagePreview extends StatelessWidget {
  const _ImagePreview({
    super.key,
    required this.selectedImage,
    required this.currentReference,
  });

  final XFile? selectedImage;
  final String currentReference;

  @override
  Widget build(BuildContext context) {
    return ClipRRect(
      borderRadius: BorderRadius.circular(18),
      child: AspectRatio(aspectRatio: 16 / 9, child: _buildImage()),
    );
  }

  Widget _buildImage() {
    if (selectedImage != null) {
      return Image.file(
        File(selectedImage!.path),
        fit: BoxFit.cover,
        errorBuilder: _imageError,
      );
    }

    final reference = currentReference.trim();
    final localFile = File(reference);
    if (reference.isNotEmpty && localFile.existsSync()) {
      return Image.file(
        localFile,
        fit: BoxFit.cover,
        errorBuilder: _imageError,
      );
    }

    final uri = Uri.tryParse(reference);
    final imageUrl = uri != null && uri.hasScheme
        ? reference
        : '${Environment.apiBaseUrl}${reference.startsWith('/') ? '' : '/'}$reference';
    return Image.network(
      imageUrl,
      fit: BoxFit.cover,
      loadingBuilder: (context, child, progress) => progress == null
          ? child
          : const Center(child: CircularProgressIndicator()),
      errorBuilder: _imageError,
    );
  }

  Widget _imageError(BuildContext context, Object error, StackTrace? stack) {
    return Container(
      color: Theme.of(context).colorScheme.surfaceContainerHighest,
      alignment: Alignment.center,
      child: const Column(
        mainAxisSize: MainAxisSize.min,
        children: [
          Icon(Icons.broken_image_outlined, size: 38),
          SizedBox(height: 8),
          Text('No se pudo mostrar la imagen'),
        ],
      ),
    );
  }
}

class _OptionDropdown extends StatelessWidget {
  const _OptionDropdown({
    required this.label,
    required this.icon,
    required this.value,
    required this.options,
    required this.enabled,
    required this.onChanged,
  });

  final String label;
  final IconData icon;
  final int? value;
  final List<ProductOption> options;
  final bool enabled;
  final ValueChanged<int?> onChanged;

  @override
  Widget build(BuildContext context) {
    return DropdownButtonFormField<int>(
      initialValue: value,
      isExpanded: true,
      decoration: InputDecoration(labelText: label, prefixIcon: Icon(icon)),
      items: options
          .map(
            (option) => DropdownMenuItem<int>(
              value: option.id,
              child: Text(option.label, overflow: TextOverflow.ellipsis),
            ),
          )
          .toList(),
      onChanged: enabled ? onChanged : null,
      validator: (value) => value == null ? 'Selecciona una opción.' : null,
    );
  }
}

class _ProductFormHeader extends StatelessWidget {
  const _ProductFormHeader({required this.isEditing});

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
            radius: 27,
            backgroundColor: Colors.white,
            child: Icon(
              isEditing ? Icons.edit_note : Icons.add_business_outlined,
              color: Theme.of(context).colorScheme.primary,
            ),
          ),
          const SizedBox(width: 14),
          Expanded(
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Text(
                  isEditing ? 'Actualiza el producto' : 'Agrega al catálogo',
                  style: const TextStyle(
                    fontSize: 18,
                    fontWeight: FontWeight.w900,
                  ),
                ),
                const SizedBox(height: 3),
                const Text('Los cambios se enviarán al backend compartido.'),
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
