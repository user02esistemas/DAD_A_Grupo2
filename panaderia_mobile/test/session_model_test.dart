import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/features/auth/models/session.dart';

void main() {
  test('Session parses login response data', () {
    final session = Session.fromJson({
      'token': 'abc123',
      'usuario': {
        'usuarioId': 1,
        'nombreUsuario': 'admin',
        'persona': {'nombre': 'Admin', 'apellido': 'Principal'},
      },
      'roles': [
        {'rolId': 1, 'nombre': 'Administrador'},
      ],
      'permisos': [
        {'permisoId': 1, 'nombre': 'productos.listar'},
      ],
    });

    expect(session.token, 'abc123');
    expect(session.user.nombreUsuario, 'admin');
    expect(session.roles.first.nombre, 'Administrador');
    expect(session.permissions.first.nombre, 'productos.listar');
  });
}
