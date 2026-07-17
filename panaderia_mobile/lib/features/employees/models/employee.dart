class Employee {
  const Employee({
    required this.trabajadorId,
    required this.personaId,
    required this.nombre,
    required this.apellido,
    required this.tipoDocumentoId,
    this.tipoDocumentoNombre,
    required this.numeroDocumento,
    this.email,
    this.telefono,
    this.direccion,
    required this.fechaNacimiento,
    required this.cargoId,
    this.cargoNombre,
    required this.fechaInicio,
    this.fechaFin,
    required this.salario,
    this.deletedAt,
  });

  final int trabajadorId;
  final int personaId;
  final String nombre;
  final String apellido;
  final int tipoDocumentoId;
  final String? tipoDocumentoNombre;
  final String numeroDocumento;
  final String? email;
  final String? telefono;
  final String? direccion;
  final DateTime fechaNacimiento;
  final int cargoId;
  final String? cargoNombre;
  final DateTime fechaInicio;
  final DateTime? fechaFin;
  final double salario;
  final DateTime? deletedAt;

  String get nombreCompleto => '$nombre $apellido'.trim();
  bool get activo => deletedAt == null;

  factory Employee.fromJson(Map<String, dynamic> json) {
    final persona = json['persona'] is Map<String, dynamic>
        ? json['persona'] as Map<String, dynamic>
        : const <String, dynamic>{};
    return Employee(
      trabajadorId: (json['trabajadorId'] as num?)?.toInt() ?? 0,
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
      fechaNacimiento: _parseDate(persona['fechaNacimiento']) ?? DateTime(1900),
      cargoId: (json['cargoId'] as num?)?.toInt() ?? 0,
      cargoNombre: json['cargoNombre']?.toString(),
      fechaInicio: _parseDate(json['fechaInicio']) ?? DateTime(1900),
      fechaFin: _parseDate(json['fechaFin']),
      salario: (json['salario'] as num?)?.toDouble() ?? 0,
      deletedAt: _parseDate(json['deletedAt']),
    );
  }

  Map<String, dynamic> toRequestJson() => {
    'nombre': nombre.trim(),
    'apellido': apellido.trim(),
    'tipoDocumentoId': tipoDocumentoId,
    'numeroDocumento': numeroDocumento.trim(),
    'email': _emptyToNull(email),
    'telefono': _emptyToNull(telefono),
    'direccion': _emptyToNull(direccion),
    'fechaNacimiento': formatDate(fechaNacimiento),
    'cargoId': cargoId,
    'fechaInicio': formatDate(fechaInicio),
    'fechaFin': fechaFin == null ? null : formatDate(fechaFin!),
    'salario': salario,
  };

  static String formatDate(DateTime date) {
    final month = date.month.toString().padLeft(2, '0');
    final day = date.day.toString().padLeft(2, '0');
    return '${date.year}-$month-$day';
  }

  static DateTime? _parseDate(Object? value) {
    final text = value?.toString().trim();
    if (text == null || text.isEmpty) return null;
    return DateTime.tryParse(text);
  }

  static String? _nullableString(Object? value) {
    final text = value?.toString().trim();
    return text == null || text.isEmpty ? null : text;
  }

  static String? _emptyToNull(String? value) {
    final text = value?.trim();
    return text == null || text.isEmpty ? null : text;
  }
}
