import 'package:flutter/foundation.dart';

import '../../../core/network/api_exception.dart';
import '../../products/models/product.dart';
import '../models/payment_method.dart';
import '../models/sale.dart';
import '../models/sale_detail.dart';
import '../models/voucher_type.dart';
import '../repositories/sale_repository.dart';

class QuickSaleViewModel extends ChangeNotifier {
  QuickSaleViewModel(this._repository);

  final SaleRepository _repository;

  bool _submitting = false;
  bool _loadingCatalogs = false;
  String? _error;
  final List<SaleDetail> _cart = <SaleDetail>[];

  List<PaymentMethod> _paymentMethods = <PaymentMethod>[];
  List<VoucherType> _voucherTypes = <VoucherType>[];
  PaymentMethod? _selectedPaymentMethod;
  VoucherType? _selectedVoucherType;

  bool get submitting => _submitting;
  bool get loadingCatalogs => _loadingCatalogs;
  String? get error => _error;
  List<SaleDetail> get cart => List.unmodifiable(_cart);

  List<PaymentMethod> get paymentMethods => _paymentMethods;
  List<VoucherType> get voucherTypes => _voucherTypes;
  PaymentMethod? get selectedPaymentMethod => _selectedPaymentMethod;
  VoucherType? get selectedVoucherType => _selectedVoucherType;

  double get total => _cart.fold(0, (sum, item) => sum + item.subtotal);

  Future<void> loadCatalogs() async {
    _loadingCatalogs = true;
    notifyListeners();

    try {
      _paymentMethods = await _repository.getPaymentMethods();
      _voucherTypes = await _repository.getVoucherTypes();
      if (_paymentMethods.isNotEmpty) {
        _selectedPaymentMethod = _paymentMethods.first;
      }
      if (_voucherTypes.isNotEmpty) {
        _selectedVoucherType = _voucherTypes.first;
      }
    } on ApiException catch (error) {
      _error = error.message;
    } catch (_) {
      _error = 'No se pudieron cargar los catalogos.';
    } finally {
      _loadingCatalogs = false;
      notifyListeners();
    }
  }

  void selectPaymentMethod(PaymentMethod method) {
    _selectedPaymentMethod = method;
    notifyListeners();
  }

  void selectVoucherType(VoucherType type) {
    _selectedVoucherType = type;
    notifyListeners();
  }

  void addProduct(Product product, int cantidad, double precioUnitario) {
    final index = _cart.indexWhere(
      (item) => item.productoId == product.productoId,
    );
    if (index != -1) {
      final existing = _cart[index];
      _cart[index] = SaleDetail(
        ventaId: existing.ventaId,
        productoId: existing.productoId,
        productoNombre: existing.productoNombre,
        cantidad: existing.cantidad + cantidad,
        precioUnitario: precioUnitario,
        subtotal: (existing.cantidad + cantidad) * precioUnitario,
      );
    } else {
      _cart.add(
        SaleDetail(
          ventaId: 0,
          productoId: product.productoId,
          productoNombre: product.nombre,
          cantidad: cantidad,
          precioUnitario: precioUnitario,
          subtotal: cantidad * precioUnitario,
        ),
      );
    }
    notifyListeners();
  }

  void removeProduct(int productoId) {
    _cart.removeWhere((item) => item.productoId == productoId);
    notifyListeners();
  }

  void incrementProduct(int productoId) {
    final index = _cart.indexWhere((item) => item.productoId == productoId);
    if (index == -1) return;

    final item = _cart[index];
    _cart[index] = SaleDetail(
      ventaId: item.ventaId,
      productoId: item.productoId,
      productoNombre: item.productoNombre,
      cantidad: item.cantidad + 1,
      precioUnitario: item.precioUnitario,
      subtotal: (item.cantidad + 1) * item.precioUnitario,
    );
    notifyListeners();
  }

  void decrementProduct(int productoId) {
    final index = _cart.indexWhere((item) => item.productoId == productoId);
    if (index == -1) return;

    final item = _cart[index];
    if (item.cantidad == 1) {
      _cart.removeAt(index);
    } else {
      _cart[index] = SaleDetail(
        ventaId: item.ventaId,
        productoId: item.productoId,
        productoNombre: item.productoNombre,
        cantidad: item.cantidad - 1,
        precioUnitario: item.precioUnitario,
        subtotal: (item.cantidad - 1) * item.precioUnitario,
      );
    }
    notifyListeners();
  }

  void clearCart() {
    _cart.clear();
    notifyListeners();
  }

  Future<Sale?> submit({int? clienteId, int? sesionCajaId}) async {
    if (_cart.isEmpty) {
      _error = 'Agrega al menos un producto antes de registrar la venta.';
      notifyListeners();
      return null;
    }
    if (_selectedPaymentMethod == null) {
      _error = 'Selecciona un metodo de pago.';
      notifyListeners();
      return null;
    }
    if (_selectedVoucherType == null) {
      _error = 'Selecciona un tipo de comprobante.';
      notifyListeners();
      return null;
    }

    _submitting = true;
    _error = null;
    notifyListeners();

    try {
      final sale = Sale(
        ventaId: 0,
        clienteId: clienteId,
        metodoPagoId: _selectedPaymentMethod!.metodoPagoId,
        comprobanteId: _selectedVoucherType!.comprobanteId,
        sesionCajaId: sesionCajaId,
        montoTotal: total,
        detalles: _cart,
      );
      final result = await _repository.register(sale);
      _cart.clear();
      return result;
    } on ApiException catch (error) {
      _error = error.message;
      return null;
    } catch (_) {
      _error = 'No se pudo registrar la venta.';
      return null;
    } finally {
      _submitting = false;
      notifyListeners();
    }
  }
}
