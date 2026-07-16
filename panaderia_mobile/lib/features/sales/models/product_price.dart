class ProductPrice {
  const ProductPrice({
    required this.precioId,
    required this.productoId,
    required this.nombrePrecio,
    required this.precio,
  });

  final int precioId;
  final int productoId;
  final String nombrePrecio;
  final double precio;

  factory ProductPrice.fromJson(Map<String, dynamic> json) {
    return ProductPrice(
      precioId: (json['precioId'] as num?)?.toInt() ?? 0,
      productoId: (json['productoId'] as num?)?.toInt() ?? 0,
      nombrePrecio: json['nombrePrecio']?.toString() ?? '',
      precio: (json['precio'] as num?)?.toDouble() ?? 0,
    );
  }
}