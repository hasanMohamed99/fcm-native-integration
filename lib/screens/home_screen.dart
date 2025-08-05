import 'dart:async';
import 'package:fcm_real/helpers/extensions.dart';
import 'package:fcm_real/helpers/native_functions.dart';
import 'package:fcm_real/screens/call_room_screen.dart';
import 'package:flutter/material.dart';
import 'package:flutter/services.dart';

class HomeScreen extends StatefulWidget {
  const HomeScreen({super.key});

  @override
  State<HomeScreen> createState() => _HomeScreenState();
}

class _HomeScreenState extends State<HomeScreen> {
  final callStatusController = StreamController<String>.broadcast();
  void updateCallStatus(String status) {
    if (!callStatusController.isClosed) {
      callStatusController.add(status);
    }
  }

  @override
  void initState() {
    super.initState();
    NativeFunctions.channel.setMethodCallHandler(_handleNativeMethodCall);
  }

  Future<dynamic> _handleNativeMethodCall(MethodCall call) async {
    switch (call.method) {
      case 'answerCall':
        WidgetsBinding.instance.addPostFrameCallback((_) {
          Navigator.of(context).push(
            PageRouteBuilder(
              pageBuilder: (context, animation, secondaryAnimation) => const CallRoomScreen(),
              transitionsBuilder: (context, animation, secondaryAnimation, child) {
                const begin = Offset(1.0, 0.0);
                const end = Offset.zero;
                const curve = Curves.ease;

                final tween = Tween(begin: begin, end: end).chain(CurveTween(curve: curve));
                final offsetAnimation = animation.drive(tween);

                return SlideTransition(position: offsetAnimation, child: child);
              },
            ),
          );
        });
        updateCallStatus('User answer the call');
        break;
      case 'declineCall':
        "User declined the call.".orangeDebugPrint();
        updateCallStatus('User declined the call');
        break;
      default:
        "Unknown method ${call.method}".redDebugPrint();
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(title: const Text('Flutter Native Notification')),
      body: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        spacing: 16.0,
        children: [
          StreamBuilder<String>(
            stream: callStatusController.stream,
            initialData: 'No one',
            builder: (context, snapshot) {
              return Center(
                child: Text(
                  snapshot.data!,
                  style: const TextStyle(fontSize: 24, fontWeight: FontWeight.bold),
                  textAlign: TextAlign.center,
                ),
              );
            },
          ),
          Center(
            child: ElevatedButton(
              onPressed: () async {
                NativeFunctions.getFCMToken().then((value) {
                  value.toString().greenDebugPrint();
                });
              },
              child: const Text('Generate FCM Token'),
            ),
          ),
        ],
      ),
    );
  }
}
