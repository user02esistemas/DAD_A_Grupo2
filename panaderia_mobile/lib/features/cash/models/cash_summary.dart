class CashSummary {
  const CashSummary({
    required this.initialAmount,
    required this.salesTotal,
    required this.incomeTotal,
    required this.expensesTotal,
    required this.withdrawalsTotal,
    required this.expectedAmount,
  });

  final double initialAmount;
  final double salesTotal;
  final double incomeTotal;
  final double expensesTotal;
  final double withdrawalsTotal;
  final double expectedAmount;

  double get totalOutflows => expensesTotal + withdrawalsTotal;

  factory CashSummary.fromJson(Map<String, dynamic> json) {
    return CashSummary(
      initialAmount: (json['montoInicial'] as num?)?.toDouble() ?? 0,
      salesTotal: (json['totalVentas'] as num?)?.toDouble() ?? 0,
      incomeTotal: (json['totalIngresos'] as num?)?.toDouble() ?? 0,
      expensesTotal: (json['totalEgresos'] as num?)?.toDouble() ?? 0,
      withdrawalsTotal: (json['totalRetiros'] as num?)?.toDouble() ?? 0,
      expectedAmount: (json['montoEsperado'] as num?)?.toDouble() ?? 0,
    );
  }
}
