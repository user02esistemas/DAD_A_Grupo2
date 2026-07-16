import 'package:intl/intl.dart';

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
  final int stock;

  String get stockLabel => NumberFormat.decimalPattern('es_PE').format(stock);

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
      stock: (json['stock'] as num?)?.toInt() ?? 0,
    );
  }
}
