import 'package:intl/intl.dart';

import 'product_price.dart';

class Product {
  const Product({
    required this.productoId,
    required this.nombre,
    this.descripcion,
    this.categoriaId,
    this.categoriaNombre,
    this.unidadMedidaId,
    this.unidadMedidaNombre,
    this.unidadMedidaAbreviatura,
    this.unidadVentaMinima,
    this.medida,
    this.foto,
    this.precios = const <ProductPrice>[],
    required this.stock,
  });

  final int productoId;
  final String nombre;
  final String? descripcion;
  final int? categoriaId;
  final String? categoriaNombre;
  final int? unidadMedidaId;
  final String? unidadMedidaNombre;
  final String? unidadMedidaAbreviatura;
  final int? unidadVentaMinima;
  final double? medida;
  final String? foto;
  final List<ProductPrice> precios;
  final int stock;

  String get stockLabel => NumberFormat.decimalPattern('es_PE').format(stock);
  bool get hasLowStock => stock <= 5;
  String get unitLabel {
    final name = unidadMedidaNombre?.trim();
    final abbreviation = unidadMedidaAbreviatura?.trim();
    if (name != null &&
        name.isNotEmpty &&
        abbreviation != null &&
        abbreviation.isNotEmpty) {
      return '$name ($abbreviation)';
    }
    return name?.isNotEmpty == true
        ? name!
        : abbreviation?.isNotEmpty == true
        ? abbreviation!
        : 'No especificada';
  }

  ProductPrice? get primaryPrice {
    if (precios.isEmpty) return null;
    return precios.first;
  }

  factory Product.fromJson(Map<String, dynamic> json) {
    return Product(
      productoId: (json['productoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
      descripcion: json['descripcion']?.toString(),
      categoriaId: (json['categoriaId'] as num?)?.toInt(),
      categoriaNombre: json['categoriaNombre']?.toString(),
      unidadMedidaId: (json['unidadMedidaId'] as num?)?.toInt(),
      unidadMedidaNombre: json['unidadMedidaNombre']?.toString(),
      unidadMedidaAbreviatura: json['unidadMedidaAbreviatura']?.toString(),
      unidadVentaMinima: (json['unidadVentaMinima'] as num?)?.toInt(),
      medida: (json['medida'] as num?)?.toDouble(),
      foto: json['foto']?.toString(),
      precios: _parsePrices(json['precios']),
      stock: (json['stock'] as num?)?.toInt() ?? 0,
    );
  }

  Map<String, dynamic> toRequestJson() => {
    'nombre': nombre.trim(),
    'descripcion': _emptyToNull(descripcion),
    'categoriaId': categoriaId,
    'stock': stock,
    'unidadVentaMinima': unidadVentaMinima,
    'unidadMedidaId': unidadMedidaId,
    'medida': medida,
    'foto': _emptyToNull(foto),
  };

  static List<ProductPrice> _parsePrices(Object? value) {
    if (value is! List) return const <ProductPrice>[];
    return value
        .whereType<Map<String, dynamic>>()
        .map(ProductPrice.fromJson)
        .toList();
  }

  static String? _emptyToNull(String? value) {
    final text = value?.trim();
    return text == null || text.isEmpty ? null : text;
  }
}
