class CashBox {
  const CashBox({
    required this.id,
    required this.name,
    this.description,
    required this.active,
  });

  final int id;
  final String name;
  final String? description;
  final bool active;

  factory CashBox.fromJson(Map<String, dynamic> json) {
    return CashBox(
      id: (json['cajaId'] as num?)?.toInt() ?? 0,
      name: json['nombre']?.toString() ?? 'Caja',
      description: json['descripcion']?.toString(),
      active: json['activa'] as bool? ?? true,
    );
  }
}
