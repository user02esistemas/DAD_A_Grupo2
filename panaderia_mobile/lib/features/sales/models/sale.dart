// lib/features/sales/models/sale.dart
// Espejo de VentaDTO (PanaderiaRMIInterface/src/dto/venta/VentaDTO.java)
import 'sale_detail.dart';

class Sale {
  const Sale({
    required this.ventaId,
    this.fecha,
    this.clienteId,
    this.clienteNombre,
    this.trabajadorId = 0,
    this.trabajadorNombre,
    required this.metodoPagoId,
    this.metodoPagoNombre,
    required this.comprobanteId,
    this.comprobanteNombre,
    this.numeracion,
    required this.montoTotal,
    this.sesionCajaId,
    this.cajaNombre,
    this.estado,
    this.detalles = const <SaleDetail>[],
  });

  final int ventaId;
  final DateTime? fecha;
  final int? clienteId;
  final String? clienteNombre;
  final int trabajadorId;
  final String? trabajadorNombre;
  final int metodoPagoId;
  final String? metodoPagoNombre;
  final int comprobanteId;
  final String? comprobanteNombre;
  final String? numeracion;
  final double montoTotal;
  final int? sesionCajaId;
  final String? cajaNombre;
  final String? estado;
  final List<SaleDetail> detalles;

  factory Sale.fromJson(Map<String, dynamic> json) {
    final detallesJson = json['detalles'];
    return Sale(
      ventaId: (json['ventaId'] as num?)?.toInt() ?? 0,
      fecha: json['fecha'] != null
          ? DateTime.tryParse(json['fecha'].toString())
          : null,
      clienteId: (json['clienteId'] as num?)?.toInt(),
      clienteNombre: json['clienteNombre']?.toString(),
      trabajadorId: (json['trabajadorId'] as num?)?.toInt() ?? 0,
      trabajadorNombre: json['trabajadorNombre']?.toString(),
      metodoPagoId: (json['metodoPagoId'] as num?)?.toInt() ?? 0,
      metodoPagoNombre: json['metodoPagoNombre']?.toString(),
      comprobanteId: (json['comprobanteId'] as num?)?.toInt() ?? 0,
      comprobanteNombre: json['comprobanteNombre']?.toString(),
      numeracion: json['numeracion']?.toString(),
      montoTotal: (json['montoTotal'] as num?)?.toDouble() ?? 0,
      sesionCajaId: (json['sesionCajaId'] as num?)?.toInt(),
      cajaNombre: json['cajaNombre']?.toString(),
      estado: json['estado']?.toString(),
      detalles: detallesJson is List
          ? detallesJson
                .whereType<Map<String, dynamic>>()
                .map(SaleDetail.fromJson)
                .toList()
          : const <SaleDetail>[],
    );
  }

  // Para el registro de venta rápida (POST /api/ventas)
  Map<String, dynamic> toJson() => {
    'clienteId': clienteId,
    'metodoPagoId': metodoPagoId,
    'comprobanteId': comprobanteId,
    'sesionCajaId': sesionCajaId,
    'detalles': detalles.map((detalle) => detalle.toJson()).toList(),
  };
}
