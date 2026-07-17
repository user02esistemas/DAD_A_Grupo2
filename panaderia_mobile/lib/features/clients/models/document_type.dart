class DocumentType {
  const DocumentType({
    required this.tipoDocumentoId,
    required this.nombre,
    required this.longitud,
  });

  final int tipoDocumentoId;
  final String nombre;
  final int longitud;

  factory DocumentType.fromJson(Map<String, dynamic> json) {
    return DocumentType(
      tipoDocumentoId: (json['tipoDocumentoId'] as num?)?.toInt() ?? 0,
      nombre: json['nombre']?.toString() ?? '',
      longitud: (json['longitud'] as num?)?.toInt() ?? 0,
    );
  }
}
