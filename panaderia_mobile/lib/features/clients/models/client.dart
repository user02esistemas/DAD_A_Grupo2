class Client {
  const Client({
    required this.clienteId,
    required this.personaId,
    required this.nombre,
    required this.apellido,
    required this.tipoDocumentoId,
    this.tipoDocumentoNombre,
    required this.numeroDocumento,
    this.email,
    this.telefono,
    this.direccion,
  });

  final int clienteId;
  final int personaId;
  final String nombre;
  final String apellido;
  final int tipoDocumentoId;
  final String? tipoDocumentoNombre;
  final String numeroDocumento;
  final String? email;
  final String? telefono;
  final String? direccion;

  String get nombreCompleto => '$nombre $apellido'.trim();
  String get iniciales {
    final parts = nombreCompleto
        .split(RegExp(r'\s+'))
        .where((part) => part.isNotEmpty)
        .toList();
    if (parts.isEmpty) return 'CL';
    if (parts.length == 1) return parts.first.substring(0, 1).toUpperCase();
    return '${parts.first.substring(0, 1)}${parts.last.substring(0, 1)}'
        .toUpperCase();
  }

  factory Client.fromJson(Map<String, dynamic> json) {
    final persona = json['persona'] is Map<String, dynamic>
        ? json['persona'] as Map<String, dynamic>
        : const <String, dynamic>{};

    return Client(
      clienteId: (json['clienteId'] as num?)?.toInt() ?? 0,
      personaId:
          (json['personaId'] as num?)?.toInt() ??
          (persona['personaId'] as num?)?.toInt() ??
          0,
      nombre: persona['nombre']?.toString() ?? '',
      apellido: persona['apellido']?.toString() ?? '',
      tipoDocumentoId: (persona['tipoDocumentoId'] as num?)?.toInt() ?? 0,
      tipoDocumentoNombre: persona['tipoDocumentoNombre']?.toString(),
      numeroDocumento: persona['numeroDocumento']?.toString() ?? '',
      email: _nullableString(persona['email']),
      telefono: _nullableString(persona['telefono']),
      direccion: _nullableString(persona['direccion']),
    );
  }

  Map<String, dynamic> toRequestJson() => {
    if (personaId > 0) 'personaId': personaId,
    'nombre': nombre.trim(),
    'apellido': apellido.trim(),
    'tipoDocumentoId': tipoDocumentoId,
    'numeroDocumento': numeroDocumento.trim(),
    'email': _emptyToNull(email),
    'telefono': _emptyToNull(telefono),
    'direccion': _emptyToNull(direccion),
  };

  static String? _nullableString(Object? value) {
    final text = value?.toString().trim();
    return text == null || text.isEmpty ? null : text;
  }

  static String? _emptyToNull(String? value) {
    final text = value?.trim();
    return text == null || text.isEmpty ? null : text;
  }
}
