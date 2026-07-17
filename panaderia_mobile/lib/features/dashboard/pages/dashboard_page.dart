import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:intl/intl.dart';
import 'package:provider/provider.dart';

import '../../../core/permissions/permission_service.dart';
import '../../../core/session/session_manager.dart';
import '../../../core/widgets/empty_state.dart';
import '../../../core/widgets/loading_view.dart';
import '../../home/widgets/main_drawer.dart';
import '../models/dashboard_data.dart';
import '../viewmodels/dashboard_view_model.dart';

enum _DashboardPeriod { today, week }

class DashboardPage extends StatefulWidget {
  const DashboardPage({super.key});

  @override
  State<DashboardPage> createState() => _DashboardPageState();
}

class _DashboardPageState extends State<DashboardPage> {
  _DashboardPeriod _period = _DashboardPeriod.today;
  int? _selectedTrendIndex;

  @override
  Widget build(BuildContext context) {
    final viewModel = context.watch<DashboardViewModel>();
    final permissions = context.read<PermissionService>();

    return Scaffold(
      appBar: AppBar(
        title: const Text('Dashboard'),
        actions: [
          IconButton(
            tooltip: 'Actualizar',
            onPressed: viewModel.loading ? null : viewModel.refresh,
            icon: const Icon(Icons.refresh),
          ),
        ],
      ),
      drawer: const MainDrawer(currentRoute: '/home'),
      body: !viewModel.canLoad
          ? _PermissionRequired(
              canCreateSale: permissions.has('ventas.crear'),
              canViewSales: permissions.has('ventas.listar'),
              canViewProducts: permissions.has('productos.listar'),
            )
          : RefreshIndicator(
              onRefresh: viewModel.refresh,
              child: _DashboardBody(
                viewModel: viewModel,
                period: _period,
                selectedTrendIndex: _selectedTrendIndex,
                onPeriodChanged: (period) => setState(() => _period = period),
                onTrendSelected: (index) =>
                    setState(() => _selectedTrendIndex = index),
              ),
            ),
    );
  }
}

class _DashboardBody extends StatelessWidget {
  const _DashboardBody({
    required this.viewModel,
    required this.period,
    required this.selectedTrendIndex,
    required this.onPeriodChanged,
    required this.onTrendSelected,
  });

  final DashboardViewModel viewModel;
  final _DashboardPeriod period;
  final int? selectedTrendIndex;
  final ValueChanged<_DashboardPeriod> onPeriodChanged;
  final ValueChanged<int> onTrendSelected;

  @override
  Widget build(BuildContext context) {
    if (viewModel.loading && viewModel.data == null) {
      return ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        children: const [
          SizedBox(
            height: 420,
            child: LoadingView(message: 'Cargando dashboard...'),
          ),
        ],
      );
    }

    if (viewModel.error != null && viewModel.data == null) {
      return ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        children: [
          const SizedBox(height: 130),
          EmptyState(
            title: 'No se pudo cargar el dashboard',
            message: viewModel.error,
            icon: Icons.cloud_off_outlined,
          ),
          Center(
            child: FilledButton.icon(
              onPressed: viewModel.load,
              icon: const Icon(Icons.refresh),
              label: const Text('Reintentar'),
            ),
          ),
        ],
      );
    }

    final data = viewModel.data;
    if (data == null || data.isEmpty) {
      return ListView(
        physics: const AlwaysScrollableScrollPhysics(),
        children: [
          const SizedBox(height: 130),
          const EmptyState(
            title: 'Aún no hay actividad para analizar',
            message:
                'Las ventas y productos aparecerán aquí cuando se registren.',
            icon: Icons.insights_outlined,
          ),
          Center(
            child: OutlinedButton.icon(
              onPressed: viewModel.refresh,
              icon: const Icon(Icons.refresh),
              label: const Text('Actualizar'),
            ),
          ),
        ],
      );
    }

    return _DashboardContent(
      data: data,
      period: period,
      selectedTrendIndex: selectedTrendIndex,
      isRefreshing: viewModel.loading,
      loadError: viewModel.error,
      onPeriodChanged: onPeriodChanged,
      onTrendSelected: onTrendSelected,
    );
  }
}

class _DashboardContent extends StatelessWidget {
  const _DashboardContent({
    required this.data,
    required this.period,
    required this.selectedTrendIndex,
    required this.isRefreshing,
    required this.loadError,
    required this.onPeriodChanged,
    required this.onTrendSelected,
  });

  final DashboardData data;
  final _DashboardPeriod period;
  final int? selectedTrendIndex;
  final bool isRefreshing;
  final String? loadError;
  final ValueChanged<_DashboardPeriod> onPeriodChanged;
  final ValueChanged<int> onTrendSelected;

  @override
  Widget build(BuildContext context) {
    final permissions = context.read<PermissionService>();
    final session = context.watch<SessionManager>().session;
    final trendTickets = data.tendenciaUltimos7Dias.fold<int>(
      0,
      (total, item) => total + item.ventasRegistradas,
    );
    final focusAmount = period == _DashboardPeriod.today
        ? data.ventasDelDia
        : data.ventasUltimos7Dias;
    final focusTickets = period == _DashboardPeriod.today
        ? data.ventasRegistradas
        : trendTickets;
    final periodLabel = period == _DashboardPeriod.today ? 'hoy' : 'en 7 días';

    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.fromLTRB(16, 8, 16, 28),
      children: [
        _HeroCard(
          userName:
              session?.user.nombreCompleto ??
              session?.user.nombreUsuario ??
              'equipo',
          amount: focusAmount,
          tickets: focusTickets,
          periodLabel: periodLabel,
        ),
        const SizedBox(height: 16),
        SegmentedButton<_DashboardPeriod>(
          segments: const [
            ButtonSegment(value: _DashboardPeriod.today, label: Text('Día')),
            ButtonSegment(value: _DashboardPeriod.week, label: Text('7 días')),
          ],
          selected: {period},
          showSelectedIcon: false,
          onSelectionChanged: (selected) => onPeriodChanged(selected.first),
        ),
        const SizedBox(height: 16),
        if (loadError != null)
          _InlineNotice(message: 'Mostrando datos anteriores: $loadError'),
        if (loadError != null) const SizedBox(height: 12),
        _MetricsGrid(
          data: data,
          isWeeklyFocus: period == _DashboardPeriod.week,
        ),
        const SizedBox(height: 24),
        _SectionHeader(
          title: 'Tendencia de ventas',
          subtitle: 'Toca una barra para ver el detalle diario',
          trailing: isRefreshing
              ? const SizedBox(
                  height: 18,
                  width: 18,
                  child: CircularProgressIndicator(strokeWidth: 2),
                )
              : null,
        ),
        const SizedBox(height: 10),
        _TrendCard(
          trends: data.tendenciaUltimos7Dias,
          selectedIndex: selectedTrendIndex,
          onSelected: onTrendSelected,
        ),
        const SizedBox(height: 24),
        _SectionHeader(
          title: 'Productos más vendidos',
          subtitle: 'Unidades y facturación acumulada',
        ),
        const SizedBox(height: 10),
        _RankingCard<DashboardTopProduct>(
          items: data.productosMasVendidos.take(5).toList(),
          emptyText: 'Todavía no hay productos vendidos en el período.',
          icon: Icons.inventory_2_outlined,
          title: (item) => item.nombreProducto,
          subtitle: (item) => '${item.cantidadVendida} unidades vendidas',
          amount: (item) => item.montoTotal,
        ),
        const SizedBox(height: 24),
        _SectionHeader(
          title: 'Trabajadores destacados',
          subtitle: 'Rendimiento por ventas registradas',
        ),
        const SizedBox(height: 10),
        _RankingCard<DashboardTopWorker>(
          items: data.trabajadoresDestacados.take(5).toList(),
          emptyText: 'Todavía no hay trabajadores con ventas registradas.',
          icon: Icons.workspace_premium_outlined,
          title: (item) => item.nombreTrabajador,
          subtitle: (item) => '${item.ventasRegistradas} ventas registradas',
          amount: (item) => item.montoTotal,
        ),
        const SizedBox(height: 24),
        _SectionHeader(
          title: 'Últimas ventas',
          subtitle: 'Toca una venta para revisar sus datos',
        ),
        const SizedBox(height: 10),
        _RecentSalesCard(sales: data.ventasRecientes.take(6).toList()),
        const SizedBox(height: 24),
        _QuickAccess(
          canCreateSale: permissions.has('ventas.crear'),
          canViewSales: permissions.has('ventas.listar'),
        ),
      ],
    );
  }
}

class _HeroCard extends StatelessWidget {
  const _HeroCard({
    required this.userName,
    required this.amount,
    required this.tickets,
    required this.periodLabel,
  });

  final String userName;
  final double amount;
  final int tickets;
  final String periodLabel;

  @override
  Widget build(BuildContext context) {
    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
    final today = DateFormat('dd/MM/yyyy').format(DateTime.now());

    return Container(
      padding: const EdgeInsets.all(20),
      decoration: BoxDecoration(
        borderRadius: BorderRadius.circular(24),
        gradient: const LinearGradient(
          colors: [Color(0xFF9A3412), Color(0xFFD97706)],
          begin: Alignment.topLeft,
          end: Alignment.bottomRight,
        ),
      ),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Row(
            children: [
              const Icon(Icons.insights_outlined, color: Colors.white),
              const SizedBox(width: 8),
              const Expanded(
                child: Text(
                  'Operación en seguimiento',
                  style: TextStyle(
                    color: Colors.white,
                    fontWeight: FontWeight.w800,
                  ),
                ),
              ),
              Text(today, style: const TextStyle(color: Color(0xFFFFEDD5))),
            ],
          ),
          const SizedBox(height: 18),
          Text(
            'Hola, $userName',
            style: const TextStyle(color: Color(0xFFFFEDD5)),
          ),
          const SizedBox(height: 4),
          Text(
            currency.format(amount),
            style: const TextStyle(
              color: Colors.white,
              fontWeight: FontWeight.w900,
              fontSize: 32,
            ),
          ),
          const SizedBox(height: 4),
          Text(
            '$tickets ventas registradas $periodLabel',
            style: const TextStyle(color: Color(0xFFFFEDD5)),
          ),
        ],
      ),
    );
  }
}

class _MetricsGrid extends StatelessWidget {
  const _MetricsGrid({required this.data, required this.isWeeklyFocus});

  final DashboardData data;
  final bool isWeeklyFocus;

  @override
  Widget build(BuildContext context) {
    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
    final metrics = [
      _MetricData(
        'Ventas del día',
        currency.format(data.ventasDelDia),
        Icons.today_outlined,
        !isWeeklyFocus,
      ),
      _MetricData(
        'Ticket promedio',
        currency.format(data.ticketPromedioHoy),
        Icons.receipt_long_outlined,
        !isWeeklyFocus,
      ),
      _MetricData(
        'Ventas en 7 días',
        currency.format(data.ventasUltimos7Dias),
        Icons.date_range_outlined,
        isWeeklyFocus,
      ),
      _MetricData(
        'Productos activos',
        NumberFormat.decimalPattern('es_PE').format(data.productosActivos),
        Icons.inventory_2_outlined,
        false,
      ),
      _MetricData(
        'Bajo stock',
        NumberFormat.decimalPattern('es_PE').format(data.productosBajoStock),
        Icons.warning_amber_rounded,
        data.productosBajoStock > 0,
        warning: data.productosBajoStock > 0,
      ),
    ];

    return LayoutBuilder(
      builder: (context, constraints) {
        final width = (constraints.maxWidth - 12) / 2;
        return Wrap(
          spacing: 12,
          runSpacing: 12,
          children: metrics
              .map(
                (metric) => SizedBox(
                  width: width,
                  child: _MetricCard(data: metric),
                ),
              )
              .toList(),
        );
      },
    );
  }
}

class _MetricCard extends StatelessWidget {
  const _MetricCard({required this.data});

  final _MetricData data;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    final accent = data.warning ? scheme.error : scheme.primary;

    return Card(
      color: data.focused ? scheme.primaryContainer : null,
      child: Padding(
        padding: const EdgeInsets.all(14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Icon(data.icon, color: accent),
            const SizedBox(height: 18),
            Text(
              data.value,
              maxLines: 1,
              overflow: TextOverflow.ellipsis,
              style: Theme.of(
                context,
              ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
            ),
            const SizedBox(height: 3),
            Text(data.label, style: Theme.of(context).textTheme.bodySmall),
          ],
        ),
      ),
    );
  }
}

class _MetricData {
  const _MetricData(
    this.label,
    this.value,
    this.icon,
    this.focused, {
    this.warning = false,
  });

  final String label;
  final String value;
  final IconData icon;
  final bool focused;
  final bool warning;
}

class _TrendCard extends StatelessWidget {
  const _TrendCard({
    required this.trends,
    required this.selectedIndex,
    required this.onSelected,
  });

  final List<DashboardTrend> trends;
  final int? selectedIndex;
  final ValueChanged<int> onSelected;

  @override
  Widget build(BuildContext context) {
    if (trends.isEmpty) {
      return const Card(
        child: Padding(
          padding: EdgeInsets.all(20),
          child: Text(
            'No hay ventas diarias disponibles para mostrar la tendencia.',
          ),
        ),
      );
    }

    final selected = selectedIndex == null
        ? trends.length - 1
        : selectedIndex!.clamp(0, trends.length - 1);
    final selectedTrend = trends[selected];
    final maxValue = trends.fold<double>(
      0,
      (maximum, item) => item.ventas > maximum ? item.ventas : maximum,
    );
    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');

    return Card(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(16, 18, 16, 14),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              currency.format(selectedTrend.ventas),
              style: Theme.of(
                context,
              ).textTheme.headlineSmall?.copyWith(fontWeight: FontWeight.w900),
            ),
            Text(
              '${_dateLabel(selectedTrend.fecha)} · ${selectedTrend.ventasRegistradas} tickets',
              style: Theme.of(context).textTheme.bodySmall,
            ),
            const SizedBox(height: 18),
            SizedBox(
              height: 150,
              child: Row(
                crossAxisAlignment: CrossAxisAlignment.end,
                children: List.generate(trends.length, (index) {
                  final trend = trends[index];
                  final ratio = maxValue == 0 ? 0.06 : trend.ventas / maxValue;
                  final isSelected = index == selected;
                  final color = isSelected
                      ? Theme.of(context).colorScheme.primary
                      : Theme.of(context).colorScheme.primaryContainer;
                  return Expanded(
                    child: GestureDetector(
                      behavior: HitTestBehavior.opaque,
                      onTap: () => onSelected(index),
                      child: Padding(
                        padding: const EdgeInsets.symmetric(horizontal: 3),
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.end,
                          children: [
                            AnimatedContainer(
                              duration: const Duration(milliseconds: 180),
                              height: 102 * ratio + 8,
                              decoration: BoxDecoration(
                                color: color,
                                borderRadius: const BorderRadius.vertical(
                                  top: Radius.circular(8),
                                ),
                              ),
                            ),
                            const SizedBox(height: 7),
                            Text(
                              _shortDateLabel(trend.fecha),
                              style: Theme.of(context).textTheme.labelSmall,
                            ),
                          ],
                        ),
                      ),
                    ),
                  );
                }),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _RankingCard<T> extends StatelessWidget {
  const _RankingCard({
    required this.items,
    required this.emptyText,
    required this.icon,
    required this.title,
    required this.subtitle,
    required this.amount,
  });

  final List<T> items;
  final String emptyText;
  final IconData icon;
  final String Function(T item) title;
  final String Function(T item) subtitle;
  final double Function(T item) amount;

  @override
  Widget build(BuildContext context) {
    if (items.isEmpty) {
      return Card(
        child: Padding(
          padding: const EdgeInsets.all(20),
          child: Text(emptyText),
        ),
      );
    }

    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
    return Card(
      child: Column(
        children: [
          for (var index = 0; index < items.length; index++) ...[
            ListTile(
              leading: CircleAvatar(child: Text('${index + 1}')),
              title: Text(
                title(items[index]),
                style: const TextStyle(fontWeight: FontWeight.w800),
              ),
              subtitle: Text(subtitle(items[index])),
              trailing: SizedBox(
                width: 86,
                child: Text(
                  currency.format(amount(items[index])),
                  textAlign: TextAlign.end,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontWeight: FontWeight.w900),
                ),
              ),
            ),
            if (index < items.length - 1) const Divider(height: 1, indent: 72),
          ],
        ],
      ),
    );
  }
}

class _RecentSalesCard extends StatelessWidget {
  const _RecentSalesCard({required this.sales});

  final List<DashboardRecentSale> sales;

  @override
  Widget build(BuildContext context) {
    if (sales.isEmpty) {
      return const Card(
        child: Padding(
          padding: EdgeInsets.all(20),
          child: Text('No hay ventas recientes para mostrar.'),
        ),
      );
    }

    final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
    return Card(
      child: Column(
        children: [
          for (var index = 0; index < sales.length; index++) ...[
            ListTile(
              leading: const CircleAvatar(
                child: Icon(Icons.receipt_long_outlined),
              ),
              title: Text(
                'Venta #${sales[index].ventaId}',
                style: const TextStyle(fontWeight: FontWeight.w900),
              ),
              subtitle: Text(
                [
                  sales[index].clienteNombre,
                  sales[index].metodoPagoNombre,
                ].where(_hasText).join(' · '),
                maxLines: 1,
                overflow: TextOverflow.ellipsis,
              ),
              trailing: SizedBox(
                width: 86,
                child: Text(
                  currency.format(sales[index].montoTotal),
                  textAlign: TextAlign.end,
                  maxLines: 1,
                  overflow: TextOverflow.ellipsis,
                  style: const TextStyle(fontWeight: FontWeight.w900),
                ),
              ),
              onTap: () => _showSaleDetail(context, sales[index]),
            ),
            if (index < sales.length - 1) const Divider(height: 1, indent: 72),
          ],
        ],
      ),
    );
  }
}

class _QuickAccess extends StatelessWidget {
  const _QuickAccess({required this.canCreateSale, required this.canViewSales});

  final bool canCreateSale;
  final bool canViewSales;

  @override
  Widget build(BuildContext context) {
    if (!canCreateSale && !canViewSales) return const SizedBox.shrink();

    return Wrap(
      spacing: 12,
      runSpacing: 8,
      children: [
        if (canCreateSale)
          FilledButton.icon(
            onPressed: () => context.go('/sales/new'),
            icon: const Icon(Icons.add_shopping_cart_outlined),
            label: const Text('Nueva venta'),
          ),
        if (canViewSales)
          OutlinedButton.icon(
            onPressed: () => context.go('/sales/history'),
            icon: const Icon(Icons.history),
            label: const Text('Historial'),
          ),
      ],
    );
  }
}

class _PermissionRequired extends StatelessWidget {
  const _PermissionRequired({
    required this.canCreateSale,
    required this.canViewSales,
    required this.canViewProducts,
  });

  final bool canCreateSale;
  final bool canViewSales;
  final bool canViewProducts;

  @override
  Widget build(BuildContext context) {
    return ListView(
      physics: const AlwaysScrollableScrollPhysics(),
      padding: const EdgeInsets.all(16),
      children: [
        const SizedBox(height: 80),
        const EmptyState(
          title: 'Analítica no disponible para tu usuario',
          message:
              'Necesitas el permiso reportes.listar para consultar ventas, tendencias y rankings. No se solicitó información a la API.',
          icon: Icons.lock_outline,
        ),
        const SizedBox(height: 16),
        const Text(
          'Accesos disponibles',
          style: TextStyle(fontWeight: FontWeight.w900),
        ),
        const SizedBox(height: 10),
        Wrap(
          spacing: 12,
          runSpacing: 8,
          children: [
            if (canCreateSale)
              FilledButton.icon(
                onPressed: () => context.go('/sales/new'),
                icon: const Icon(Icons.add_shopping_cart_outlined),
                label: const Text('Nueva venta'),
              ),
            if (canViewSales)
              OutlinedButton.icon(
                onPressed: () => context.go('/sales/history'),
                icon: const Icon(Icons.history),
                label: const Text('Historial'),
              ),
            if (canViewProducts)
              OutlinedButton.icon(
                onPressed: () => context.go('/products'),
                icon: const Icon(Icons.inventory_2_outlined),
                label: const Text('Productos'),
              ),
          ],
        ),
      ],
    );
  }
}

class _SectionHeader extends StatelessWidget {
  const _SectionHeader({
    required this.title,
    required this.subtitle,
    this.trailing,
  });

  final String title;
  final String subtitle;
  final Widget? trailing;

  @override
  Widget build(BuildContext context) {
    return Row(
      children: [
        Expanded(
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Text(
                title,
                style: Theme.of(
                  context,
                ).textTheme.titleMedium?.copyWith(fontWeight: FontWeight.w900),
              ),
              const SizedBox(height: 2),
              Text(subtitle, style: Theme.of(context).textTheme.bodySmall),
            ],
          ),
        ),
        if (trailing != null) trailing!,
      ],
    );
  }
}

class _InlineNotice extends StatelessWidget {
  const _InlineNotice({required this.message});

  final String message;

  @override
  Widget build(BuildContext context) {
    final scheme = Theme.of(context).colorScheme;
    return Container(
      padding: const EdgeInsets.all(12),
      decoration: BoxDecoration(
        color: scheme.errorContainer,
        borderRadius: BorderRadius.circular(12),
      ),
      child: Row(
        children: [
          Icon(Icons.info_outline, color: scheme.onErrorContainer),
          const SizedBox(width: 8),
          Expanded(
            child: Text(
              message,
              style: TextStyle(color: scheme.onErrorContainer),
            ),
          ),
        ],
      ),
    );
  }
}

bool _hasText(String? value) => value != null && value.trim().isNotEmpty;

String _dateLabel(DateTime? value) => value == null
    ? 'Fecha no disponible'
    : DateFormat('dd/MM/yyyy').format(value);

String _shortDateLabel(DateTime? value) =>
    value == null ? '-' : DateFormat('dd/MM').format(value);

void _showSaleDetail(BuildContext context, DashboardRecentSale sale) {
  final currency = NumberFormat.currency(locale: 'es_PE', symbol: 'S/ ');
  showModalBottomSheet<void>(
    context: context,
    showDragHandle: true,
    builder: (context) => SafeArea(
      child: Padding(
        padding: const EdgeInsets.fromLTRB(24, 4, 24, 28),
        child: Column(
          mainAxisSize: MainAxisSize.min,
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(
              'Venta #${sale.ventaId}',
              style: Theme.of(
                context,
              ).textTheme.titleLarge?.copyWith(fontWeight: FontWeight.w900),
            ),
            const SizedBox(height: 6),
            Text(
              _dateLabel(sale.fecha),
              style: Theme.of(context).textTheme.bodySmall,
            ),
            const SizedBox(height: 20),
            _DetailRow(
              label: 'Total',
              value: currency.format(sale.montoTotal),
              emphasized: true,
            ),
            _DetailRow(
              label: 'Cliente',
              value: sale.clienteNombre ?? 'Cliente no registrado',
            ),
            _DetailRow(
              label: 'Atendió',
              value: sale.trabajadorNombre ?? 'No especificado',
            ),
            _DetailRow(
              label: 'Pago',
              value: sale.metodoPagoNombre ?? 'No especificado',
            ),
            _DetailRow(
              label: 'Comprobante',
              value: sale.comprobanteNombre ?? 'No especificado',
            ),
          ],
        ),
      ),
    ),
  );
}

class _DetailRow extends StatelessWidget {
  const _DetailRow({
    required this.label,
    required this.value,
    this.emphasized = false,
  });

  final String label;
  final String value;
  final bool emphasized;

  @override
  Widget build(BuildContext context) {
    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 7),
      child: Row(
        children: [
          Expanded(
            child: Text(label, style: Theme.of(context).textTheme.bodyMedium),
          ),
          Text(
            value,
            style: TextStyle(
              fontWeight: emphasized ? FontWeight.w900 : FontWeight.w600,
            ),
          ),
        ],
      ),
    );
  }
}
