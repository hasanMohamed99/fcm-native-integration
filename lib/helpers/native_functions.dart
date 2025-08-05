import 'package:flutter/services.dart';

class NativeFunctions {
  static const channel = MethodChannel("com.firebase.notification.app");

  static Future<String?> getFCMToken() async {
    try {
      return await channel.invokeMethod('getFCMToken');
    } on PlatformException catch (e) {
      return "Failed to get FCM token: '${e.message}'.";
    } catch (e) {
      "Failed: '$e'.";
      return null;
    }
  }
}
