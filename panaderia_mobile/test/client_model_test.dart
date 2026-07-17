import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/features/clients/models/client.dart';

void main() {
  test('Client parses nested PersonaDTO response', () {
    final client = Client.fromJson({
      'clienteId': 7,
      'personaId': 12,
      'persona': {
        'personaId': 12,
        'nombre': 'Ana',
        'apellido': 'Torres',
        'tipoDocumentoId': 1,
        'tipoDocumentoNombre': 'DNI',
        'numeroDocumento': '12345678',
        'email': 'ana@example.com',
        'telefono': '987654321',
        'direccion': 'Av. Central 123',
      },
    });

    expect(client.clienteId, 7);
    expect(client.personaId, 12);
    expect(client.nombreCompleto, 'Ana Torres');
    expect(client.iniciales, 'AT');
    expect(client.tipoDocumentoNombre, 'DNI');
    expect(client.numeroDocumento, '12345678');
  });

  test('Client creates flat payload expected by ClienteController', () {
    const client = Client(
      clienteId: 7,
      personaId: 12,
      nombre: ' Ana ',
      apellido: ' Torres ',
      tipoDocumentoId: 1,
      numeroDocumento: '12345678',
      email: '',
      telefono: '987654321',
      direccion: ' ',
    );

    expect(client.toRequestJson(), {
      'personaId': 12,
      'nombre': 'Ana',
      'apellido': 'Torres',
      'tipoDocumentoId': 1,
      'numeroDocumento': '12345678',
      'email': null,
      'telefono': '987654321',
      'direccion': null,
    });
  });
}
