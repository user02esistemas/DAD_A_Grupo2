import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/features/employees/models/employee.dart';

void main() {
  test('Employee parses nested worker response and creates flat payload', () {
    final employee = Employee.fromJson({
      'trabajadorId': 7,
      'personaId': 12,
      'persona': {
        'personaId': 12,
        'nombre': 'Ana',
        'apellido': 'Paredes',
        'tipoDocumentoId': 1,
        'tipoDocumentoNombre': 'DNI',
        'numeroDocumento': '12345678',
        'email': 'ana@example.com',
        'telefono': '999888777',
        'direccion': 'Av. Central 123',
        'fechaNacimiento': '1994-05-18T00:00:00.000Z',
      },
      'cargoId': 2,
      'cargoNombre': 'Vendedora',
      'fechaInicio': '2026-07-16T00:00:00.000Z',
      'fechaFin': null,
      'salario': 1800.0,
      'deletedAt': null,
    });

    expect(employee.nombreCompleto, 'Ana Paredes');
    expect(employee.activo, isTrue);
    expect(Employee.formatDate(employee.fechaInicio), '2026-07-16');
    expect(employee.toRequestJson(), {
      'nombre': 'Ana',
      'apellido': 'Paredes',
      'tipoDocumentoId': 1,
      'numeroDocumento': '12345678',
      'email': 'ana@example.com',
      'telefono': '999888777',
      'direccion': 'Av. Central 123',
      'fechaNacimiento': '1994-05-18',
      'cargoId': 2,
      'fechaInicio': '2026-07-16',
      'fechaFin': null,
      'salario': 1800.0,
    });
  });
}
