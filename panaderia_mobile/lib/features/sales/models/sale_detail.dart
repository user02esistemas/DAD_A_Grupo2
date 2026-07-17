// lib/features/sales/models/sale_detail.dart
// Espejo de DetalleVentaDTO (PanaderiaRMIInterface/src/dto/venta/DetalleVentaDTO.java)
class SaleDetail {
  const SaleDetail({
    required this.ventaId,
    required this.productoId,
    required this.productoNombre,
    required this.cantidad,
    required this.precioUnitario,
    required this.subtotal,
  });

  final int ventaId;
  final int productoId;
  final String productoNombre;
  final int cantidad;
  final double precioUnitario;
  final double subtotal;

  factory SaleDetail.fromJson(Map<String, dynamic> json) {
    return SaleDetail(
      ventaId: (json['ventaId'] as num?)?.toInt() ?? 0,
      productoId: (json['productoId'] as num?)?.toInt() ?? 0,
      productoNombre: json['productoNombre']?.toString() ?? '',
      cantidad: (json['cantidad'] as num?)?.toInt() ?? 0,
      precioUnitario: (json['precioUnitario'] as num?)?.toDouble() ?? 0,
      subtotal: (json['subtotal'] as num?)?.toDouble() ?? 0,
    );
  }

  // Necesario para ENVIAR el carrito al hacer POST /api/ventas
  Map<String, dynamic> toJson() => {
        'productoId': productoId,
        'cantidad': cantidad,
        'precioUnitario': precioUnitario,
      };
}
