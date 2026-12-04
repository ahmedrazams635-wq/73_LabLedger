import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'package:go_router/go_router.dart';

import 'services/auth_service.dart';
import 'screens/login_screen.dart';
import 'screens/app_shell.dart';
import 'screens/dashboard_screen.dart';
import 'screens/patients_screen.dart';
import 'screens/samples_screen.dart';
import 'screens/test_catalog_screen.dart';
import 'screens/test_requests_screen.dart';
import 'screens/results_screen.dart';
import 'screens/inventory_screen.dart';

final AuthService authService = AuthService();

Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await authService.init();
  runApp(LabLedgerApp());
}

class LabLedgerApp extends StatelessWidget {
  LabLedgerApp({super.key});

  late final GoRouter _router = GoRouter(
    refreshListenable: authService,
    initialLocation: '/login',
    redirect: (context, state) {
      final loggedIn = authService.isLoggedIn;
      final loggingIn = state.matchedLocation == '/login';
      if (!loggedIn && !loggingIn) return '/login';
      if (loggedIn && loggingIn) return '/';
      return null;
    },
    routes: [
      GoRoute(path: '/login', builder: (context, state) => const LoginScreen()),
      ShellRoute(
        builder: (context, state, child) => AppShell(child: child),
        routes: [
          GoRoute(path: '/', builder: (context, state) => const DashboardScreen()),
          GoRoute(path: '/patients', builder: (context, state) => const PatientsScreen()),
          GoRoute(path: '/samples', builder: (context, state) => const SamplesScreen()),
          GoRoute(path: '/test-catalog', builder: (context, state) => const TestCatalogScreen()),
          GoRoute(path: '/test-requests', builder: (context, state) => const TestRequestsScreen()),
          GoRoute(path: '/results', builder: (context, state) => const ResultsScreen()),
          GoRoute(path: '/inventory', builder: (context, state) => const InventoryScreen()),
        ],
      ),
    ],
  );

  @override
  Widget build(BuildContext context) {
    return ChangeNotifierProvider.value(
      value: authService,
      child: MaterialApp.router(
        title: 'LabLedger',
        debugShowCheckedModeBanner: false,
        theme: ThemeData(
          colorSchemeSeed: const Color(0xFF0D47A1),
          useMaterial3: true,
          appBarTheme: const AppBarTheme(centerTitle: false),
        ),
        routerConfig: _router,
      ),
    );
  }
}
