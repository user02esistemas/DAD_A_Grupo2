import 'package:intl/intl.dart';

class Product {
  const Product({
    required this.productoId,
    required this.nombre,
    this.descripcion,
    this.categoriaNombre,
    this.unidadMedidaNombre,
    this.unidadMedidaAbreviatura,
    required this.stock,
  });

  final int productoId;
  final String nombre;
  final String? descripcion;
  final String? categoriaNombre;
  final String? unidadMedidaNombre;
  final String? unidadMedidaAbreviatura;
  final int stock;

  String get stockLabel => NumberFormat.decimalPattern('es_PE').format(stock);

  factory Product.fromJson(Map<String, dynamic> json) {
    return Product(
      productoId: (json['productoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
      descripcion: json['descripcion']?.toString(),
      categoriaNombre: json['categoriaNombre']?.toString(),
      unidadMedidaNombre: json['unidadMedidaNombre']?.toString(),
      unidadMedidaAbreviatura: json['unidadMedidaAbreviatura']?.toString(),
      stock: (json['stock'] as num?)?.toInt() ?? 0,
    );
  }
}
