import 'package:flutter/material.dart';
import 'package:go_router/go_router.dart';
import 'package:provider/provider.dart';

import '../services/auth_service.dart';

class AppShell extends StatelessWidget {
  final Widget child;
  const AppShell({super.key, required this.child});

  static const _destinations = [
    _NavItem('/', 'Dashboard', Icons.dashboard),
    _NavItem('/patients', 'Patients', Icons.people),
    _NavItem('/samples', 'Samples', Icons.science),
    _NavItem('/test-catalog', 'Test Catalog', Icons.list_alt),
    _NavItem('/test-requests', 'Test Requests', Icons.assignment),
    _NavItem('/results', 'Results', Icons.fact_check),
    _NavItem('/inventory', 'Inventory', Icons.inventory_2),
  ];

  @override
  Widget build(BuildContext context) {
    final auth = context.watch<AuthService>();
    final location = GoRouterState.of(context).matchedLocation;
    final selectedIndex = _destinations.indexWhere((d) => d.path == location).clamp(0, _destinations.length - 1);

    return Scaffold(
      appBar: AppBar(
        title: const Text('LabLedger'),
        actions: [
          Padding(
            padding: const EdgeInsets.symmetric(horizontal: 16),
            child: Row(
              children: [
                CircleAvatar(child: Text(auth.currentUser?.fullName.substring(0, 1) ?? '?')),
                const SizedBox(width: 8),
                Column(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  mainAxisAlignment: MainAxisAlignment.center,
                  children: [
                    Text(auth.currentUser?.fullName ?? '', style: const TextStyle(fontWeight: FontWeight.bold)),
                    Text(auth.currentUser?.role ?? '', style: const TextStyle(fontSize: 11)),
                  ],
                ),
                IconButton(
                  icon: const Icon(Icons.logout),
                  tooltip: 'Logout',
                  onPressed: () async {
                    await auth.logout();
                    if (context.mounted) context.go('/login');
                  },
                ),
              ],
            ),
          ),
        ],
      ),
      body: Row(
        children: [
          NavigationRail(
            selectedIndex: selectedIndex,
            onDestinationSelected: (i) => context.go(_destinations[i].path),
            labelType: NavigationRailLabelType.all,
            destinations: _destinations
                .map((d) => NavigationRailDestination(icon: Icon(d.icon), label: Text(d.label)))
                .toList(),
          ),
          const VerticalDivider(width: 1),
          Expanded(child: child),
        ],
      ),
    );
  }
}

class _NavItem {
  final String path;
  final String label;
  final IconData icon;
  const _NavItem(this.path, this.label, this.icon);
}
