class Position {
  const Position({required this.cargoId, required this.nombre});

  final int cargoId;
  final String nombre;

  factory Position.fromJson(Map<String, dynamic> json) {
    return Position(
      cargoId: (json['cargoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
    );
  }
}
