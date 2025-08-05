import 'package:flutter/material.dart';

class CallRoomScreen extends StatelessWidget {
  const CallRoomScreen({super.key});

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Call Room')),
      body: const Center(
        child: Text(
          'This is the call room screen.',
          style: TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
        ),
      ),
    );
  }
}
