class PaymentMethod {
  const PaymentMethod({required this.metodoPagoId, required this.nombre});

  final int metodoPagoId;
  final String nombre;

  factory PaymentMethod.fromJson(Map<String, dynamic> json) {
    return PaymentMethod(
      metodoPagoId: (json['metodoPagoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
    );
  }
}
