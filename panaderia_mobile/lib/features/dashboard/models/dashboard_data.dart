class DashboardData {
  const DashboardData({
    required this.ventasDelDia,
    required this.ventasRegistradas,
    required this.ticketPromedioHoy,
    required this.ventasUltimos7Dias,
    required this.productosActivos,
    required this.productosBajoStock,
    required this.tendenciaUltimos7Dias,
    required this.productosMasVendidos,
    required this.trabajadoresDestacados,
    required this.ventasRecientes,
  });

  final double ventasDelDia;
  final int ventasRegistradas;
  final double ticketPromedioHoy;
  final double ventasUltimos7Dias;
  final int productosActivos;
  final int productosBajoStock;
  final List<DashboardTrend> tendenciaUltimos7Dias;
  final List<DashboardTopProduct> productosMasVendidos;
  final List<DashboardTopWorker> trabajadoresDestacados;
  final List<DashboardRecentSale> ventasRecientes;

  bool get isEmpty =>
      ventasDelDia == 0 &&
      ventasRegistradas == 0 &&
      ventasUltimos7Dias == 0 &&
      productosActivos == 0 &&
      tendenciaUltimos7Dias.isEmpty &&
      productosMasVendidos.isEmpty &&
      trabajadoresDestacados.isEmpty &&
      ventasRecientes.isEmpty;

  factory DashboardData.fromJson(Map<String, dynamic> json) {
    List<T> parseList<T>(String key, T Function(Map<String, dynamic>) parser) {
      final values = json[key];
      if (values is! List) return <T>[];
      return values
          .whereType<Map>()
          .map((value) => parser(Map<String, dynamic>.from(value)))
          .toList();
    }

    return DashboardData(
      ventasDelDia: _double(json['ventasDelDia']),
      ventasRegistradas: _int(json['ventasRegistradas']),
      ticketPromedioHoy: _double(json['ticketPromedioHoy']),
      ventasUltimos7Dias: _double(json['ventasUltimos7Dias']),
      productosActivos: _int(json['productosActivos']),
      productosBajoStock: _int(json['productosBajoStock']),
      tendenciaUltimos7Dias: parseList(
        'tendenciaUltimos7Dias',
        DashboardTrend.fromJson,
      ),
      productosMasVendidos: parseList(
        'productosMasVendidos',
        DashboardTopProduct.fromJson,
      ),
      trabajadoresDestacados: parseList(
        'trabajadoresDestacados',
        DashboardTopWorker.fromJson,
      ),
      ventasRecientes: parseList(
        'ventasRecientes',
        DashboardRecentSale.fromJson,
      ),
    );
  }
}

class DashboardTrend {
  const DashboardTrend({
    required this.fecha,
    required this.ventas,
    required this.ventasRegistradas,
  });

  final DateTime? fecha;
  final double ventas;
  final int ventasRegistradas;

  factory DashboardTrend.fromJson(Map<String, dynamic> json) {
    return DashboardTrend(
      fecha: DateTime.tryParse(json['fecha']?.toString() ?? ''),
      ventas: _double(json['ventas']),
      ventasRegistradas: _int(json['ventasRegistradas']),
    );
  }
}

class DashboardTopProduct {
  const DashboardTopProduct({
    required this.nombreProducto,
    required this.cantidadVendida,
    required this.montoTotal,
  });

  final String nombreProducto;
  final int cantidadVendida;
  final double montoTotal;

  factory DashboardTopProduct.fromJson(Map<String, dynamic> json) {
    return DashboardTopProduct(
      nombreProducto:
          json['nombreProducto']?.toString() ?? 'Producto sin nombre',
      cantidadVendida: _int(json['cantidadVendida']),
      montoTotal: _double(json['montoTotal']),
    );
  }
}

class DashboardTopWorker {
  const DashboardTopWorker({
    required this.nombreTrabajador,
    required this.ventasRegistradas,
    required this.montoTotal,
  });

  final String nombreTrabajador;
  final int ventasRegistradas;
  final double montoTotal;

  factory DashboardTopWorker.fromJson(Map<String, dynamic> json) {
    return DashboardTopWorker(
      nombreTrabajador:
          json['nombreTrabajador']?.toString() ?? 'Trabajador sin nombre',
      ventasRegistradas: _int(json['ventasRegistradas']),
      montoTotal: _double(json['montoTotal']),
    );
  }
}

class DashboardRecentSale {
  const DashboardRecentSale({
    required this.ventaId,
    required this.fecha,
    required this.clienteNombre,
    required this.trabajadorNombre,
    required this.metodoPagoNombre,
    required this.comprobanteNombre,
    required this.montoTotal,
  });

  final int ventaId;
  final DateTime? fecha;
  final String? clienteNombre;
  final String? trabajadorNombre;
  final String? metodoPagoNombre;
  final String? comprobanteNombre;
  final double montoTotal;

  factory DashboardRecentSale.fromJson(Map<String, dynamic> json) {
    return DashboardRecentSale(
      ventaId: _int(json['ventaId']),
      fecha: DateTime.tryParse(json['fecha']?.toString() ?? ''),
      clienteNombre: json['clienteNombre']?.toString(),
      trabajadorNombre: json['trabajadorNombre']?.toString(),
      metodoPagoNombre: json['metodoPagoNombre']?.toString(),
      comprobanteNombre: json['comprobanteNombre']?.toString(),
      montoTotal: _double(json['montoTotal']),
    );
  }
}

double _double(dynamic value) => (value as num?)?.toDouble() ?? 0;

int _int(dynamic value) => (value as num?)?.toInt() ?? 0;
