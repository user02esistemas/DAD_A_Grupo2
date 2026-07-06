class Role {
  const Role({required this.rolId, required this.nombre, this.descripcion});

  final int rolId;
  final String nombre;
  final String? descripcion;

  factory Role.fromJson(Map<String, dynamic> json) {
    return Role(
      rolId: (json['rolId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
      descripcion: json['descripcion']?.toString(),
    );
  }

  Map<String, dynamic> toJson() => {
        'rolId': rolId,
        'nombre': nombre,
        'descripcion': descripcion,
      };
}
