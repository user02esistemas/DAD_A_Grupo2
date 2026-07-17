import 'package:flutter_test/flutter_test.dart';
import 'package:panaderia_mobile/features/products/models/product.dart';

void main() {
  test('Product parses detail, stock, unit and prices', () {
    final product = Product.fromJson({
      'productoId': 4,
      'nombre': 'Pan francés',
      'descripcion': 'Pan fresco',
      'categoriaId': 2,
      'categoriaNombre': 'Panes',
      'stock': 5,
      'unidadVentaMinima': 1,
      'unidadMedidaId': 1,
      'unidadMedidaNombre': 'Unidad',
      'unidadMedidaAbreviatura': 'und',
      'medida': 1.0,
      'precios': [
        {
          'precioId': 9,
          'productoId': 4,
          'nombreId': 3,
          'nombrePrecio': 'Precio venta',
          'precio': 0.5,
        },
      ],
    });

    expect(product.productoId, 4);
    expect(product.hasLowStock, isTrue);
    expect(product.unitLabel, 'Unidad (und)');
    expect(product.precios, hasLength(1));
    expect(product.primaryPrice?.nombreId, 3);
    expect(product.primaryPrice?.precio, 0.5);
    expect(product.primaryPrice?.toRequestJson(), {
      'nombreId': 3,
      'precio': 0.5,
    });
    expect(product.toRequestJson(), {
      'nombre': 'Pan francés',
      'descripcion': 'Pan fresco',
      'categoriaId': 2,
      'stock': 5,
      'unidadVentaMinima': 1,
      'unidadMedidaId': 1,
      'medida': 1.0,
      'foto': null,
    });
  });
}
