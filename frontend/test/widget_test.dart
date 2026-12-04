import 'package:flutter/material.dart';
import 'package:flutter_test/flutter_test.dart';

import 'package:labledger_frontend/screens/login_screen.dart';

void main() {
  testWidgets('LoginScreen shows username and password fields', (WidgetTester tester) async {
    await tester.pumpWidget(const MaterialApp(home: LoginScreen()));

    expect(find.text('LabLedger'), findsOneWidget);
    expect(find.widgetWithText(TextFormField, 'Username'), findsOneWidget);
    expect(find.widgetWithText(TextFormField, 'Password'), findsOneWidget);
    expect(find.widgetWithText(FilledButton, 'Sign in'), findsOneWidget);
  });
}
