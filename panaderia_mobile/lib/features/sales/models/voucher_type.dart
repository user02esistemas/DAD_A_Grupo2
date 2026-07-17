class VoucherType {
  const VoucherType({required this.comprobanteId, required this.nombre});

  final int comprobanteId;
  final String nombre;

  factory VoucherType.fromJson(Map<String, dynamic> json) {
    return VoucherType(
      comprobanteId: (json['comprobanteId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
    );
  }
}
