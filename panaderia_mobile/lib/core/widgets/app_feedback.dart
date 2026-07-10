import 'package:flutter/material.dart';

class AppFeedback {
  const AppFeedback._();

  static void showError(BuildContext context, String message) {
    _show(context, message, Colors.red.shade700);
  }

  static void showSuccess(BuildContext context, String message) {
    _show(context, message, Colors.green.shade700);
  }

  static void _show(BuildContext context, String message, Color color) {
    ScaffoldMessenger.of(context)
      ..clearSnackBars()
      ..showSnackBar(
        SnackBar(
          behavior: SnackBarBehavior.floating,
          backgroundColor: color,
          content: Text(message),
        ),
      );
  }
}
