class User {
  const User({required this.usuarioId, required this.nombreUsuario, this.nombreCompleto});

  final int usuarioId;
  final String nombreUsuario;
  final String? nombreCompleto;

  factory User.fromJson(Map<String, dynamic> json) {
    final persona = json['persona'] is Map<String, dynamic> ? json['persona'] as Map<String, dynamic> : null;
    final nombre = persona?['nombre']?.toString() ?? '';
    final apellido = persona?['apellido']?.toString() ?? '';
    final nombreCompleto = '$nombre $apellido'.trim();

    return User(
      usuarioId: (json['usuarioId'] as num?)?.toInt() ?? 0,
      nombreUsuario: json['nombreUsuario']?.toString() ?? '',
      nombreCompleto: nombreCompleto.isEmpty ? null : nombreCompleto,
    );
  }

  Map<String, dynamic> toJson() => {
        'usuarioId': usuarioId,
        'nombreUsuario': nombreUsuario,
        'nombreCompleto': nombreCompleto,
      };
}
