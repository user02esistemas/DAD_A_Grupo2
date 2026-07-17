import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/features/sales/models/sale.dart';
import 'package:panaderia_mobile/features/sales/models/sale_detail.dart';

void main() {
  test('Sale request payload excludes worker and includes cart details', () {
    const sale = Sale(
      ventaId: 0,
      clienteId: 3,
      trabajadorId: 12,
      metodoPagoId: 1,
      comprobanteId: 2,
      montoTotal: 7.5,
      sesionCajaId: 9,
      detalles: [
        SaleDetail(
          ventaId: 0,
          productoId: 5,
          productoNombre: 'Pan frances',
          cantidad: 3,
          precioUnitario: 2.5,
          subtotal: 7.5,
        ),
      ],
    );

    expect(sale.toJson(), {
      'clienteId': 3,
      'metodoPagoId': 1,
      'comprobanteId': 2,
      'sesionCajaId': 9,
      'detalles': [
        {'productoId': 5, 'cantidad': 3, 'precioUnitario': 2.5},
      ],
    });
    expect(sale.toJson(), isNot(contains('trabajadorId')));
  });
}
