class CashSession {
  const CashSession({
    required this.id,
    required this.cashBoxId,
    required this.cashBoxName,
    required this.initialAmount,
    required this.status,
    this.openedAt,
  });

  final int id;
  final int cashBoxId;
  final String cashBoxName;
  final double initialAmount;
  final String status;
  final DateTime? openedAt;

  bool get isOpen => status == 'ABIERTA';

  factory CashSession.fromJson(Map<String, dynamic> json) {
    return CashSession(
      id: (json['sesionCajaId'] as num?)?.toInt() ?? 0,
      cashBoxId: (json['cajaId'] as num?)?.toInt() ?? 0,
      cashBoxName: json['cajaNombre']?.toString() ?? 'Caja',
      initialAmount: (json['montoInicial'] as num?)?.toDouble() ?? 0,
      status: json['estado']?.toString() ?? '',
      openedAt: json['fechaApertura'] == null
          ? null
          : DateTime.tryParse(json['fechaApertura'].toString()),
    );
  }
}
