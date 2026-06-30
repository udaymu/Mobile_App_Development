import 'dart:io';

import 'package:flutter/material.dart';

void main() {
  runApp(const PrereqTestApp());
}

class PrereqTestApp extends StatelessWidget {
  const PrereqTestApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'Prerequisites Test',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.teal),
        useMaterial3: true,
      ),
      home: const PrereqTestPage(),
    );
  }
}

class PrereqTestPage extends StatefulWidget {
  const PrereqTestPage({super.key});

  @override
  State<PrereqTestPage> createState() => _PrereqTestPageState();
}

class _PrereqTestPageState extends State<PrereqTestPage> {
  int _tapCount = 0;

  void _incrementTap() {
    setState(() => _tapCount++);
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('Prerequisites Test'),
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
      ),
      body: ListView(
        padding: const EdgeInsets.all(24),
        children: [
          Icon(
            Icons.check_circle,
            size: 72,
            color: Colors.teal.shade600,
          ),
          const SizedBox(height: 16),
          Text(
            'Setup looks good!',
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.headlineSmall,
          ),
          const SizedBox(height: 8),
          Text(
            'If you can see this screen, Flutter built and installed the APK successfully.',
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodyMedium,
          ),
          const SizedBox(height: 32),
          _InfoCard(
            title: 'Environment',
            rows: [
              const _InfoRow(label: 'Flutter', value: '3.44.4 (stable)'),
              const _InfoRow(label: 'Dart', value: '3.12.2'),
              _InfoRow(label: 'Platform', value: Platform.operatingSystem),
              _InfoRow(
                label: 'OS version',
                value: Platform.operatingSystemVersion,
              ),
            ],
          ),
          const SizedBox(height: 16),
          _InfoCard(
            title: 'Interactive test',
            rows: [
              _InfoRow(label: 'Button taps', value: '$_tapCount'),
            ],
          ),
          const SizedBox(height: 8),
          Text(
            'Tap the + button below. If the counter increases, touch input works.',
            textAlign: TextAlign.center,
            style: Theme.of(context).textTheme.bodySmall,
          ),
        ],
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _incrementTap,
        tooltip: 'Test tap',
        child: const Icon(Icons.add),
      ),
    );
  }
}

class _InfoCard extends StatelessWidget {
  const _InfoCard({required this.title, required this.rows});

  final String title;
  final List<_InfoRow> rows;

  @override
  Widget build(BuildContext context) {
    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Text(title, style: Theme.of(context).textTheme.titleMedium),
            const Divider(height: 24),
            ...rows.map(
              (row) => Padding(
                padding: const EdgeInsets.symmetric(vertical: 4),
                child: Row(
                  crossAxisAlignment: CrossAxisAlignment.start,
                  children: [
                    Expanded(
                      flex: 2,
                      child: Text(
                        row.label,
                        style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                              color: Theme.of(context)
                                  .colorScheme
                                  .onSurfaceVariant,
                            ),
                      ),
                    ),
                    Expanded(
                      flex: 3,
                      child: Text(
                        row.value,
                        style: Theme.of(context).textTheme.bodyMedium?.copyWith(
                              fontWeight: FontWeight.w600,
                            ),
                      ),
                    ),
                  ],
                ),
              ),
            ),
          ],
        ),
      ),
    );
  }
}

class _InfoRow {
  const _InfoRow({required this.label, required this.value});

  final String label;
  final String value;
}
