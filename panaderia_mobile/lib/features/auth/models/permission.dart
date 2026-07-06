class Permission {
  const Permission({required this.permisoId, required this.nombre, this.descripcion});

  final int permisoId;
  final String nombre;
  final String? descripcion;

  factory Permission.fromJson(Map<String, dynamic> json) {
    return Permission(
      permisoId: (json['permisoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
      descripcion: json['descripcion']?.toString(),
    );
  }

  Map<String, dynamic> toJson() => {
        'permisoId': permisoId,
        'nombre': nombre,
        'descripcion': descripcion,
      };
}
