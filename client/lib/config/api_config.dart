/// API Configuration for Smart Document Scanner
/// 
/// This file contains all the endpoint configurations for connecting
/// to the backend microservices.
/// 
/// ============================================================
/// IMPORTANT: NETWORK CONFIGURATION GUIDE
/// ============================================================
/// 
/// Platform-specific host detection is now AUTOMATIC:
///   - Web/Chrome: Uses 'localhost'
///   - Android Emulator: Uses '10.0.2.2'  
///   - iOS Simulator: Uses 'localhost'
/// 
/// FOR PHYSICAL DEVICE:
///   1. Connect your phone and PC to the same WiFi network
///   2. Find your PC's IP address:
///      - Windows: Open CMD and type: ipconfig
///        Look for "IPv4 Address" under your WiFi adapter
///        Example: 192.168.1.100
///      - Mac: System Preferences > Network > WiFi > Advanced
///      - Linux: ip addr or ifconfig
///   3. Update the physicalDeviceHost constant below
///   4. Make sure your backend is running and accepting connections
///      from external hosts (may need to adjust firewall settings)
/// ============================================================

import 'package:flutter/foundation.dart' show kIsWeb, defaultTargetPlatform, TargetPlatform;

class ApiConfig {
  // ====== PHYSICAL DEVICE HOST ======
  // Set this to your PC's IP address for physical device testing
  static const String physicalDeviceHost = '192.168.1.100';
  
  /// Automatically detects the correct host based on platform
  static String get baseHost {
    if (kIsWeb) {
      return 'localhost';  // Chrome/Web browsers
    }
    // For mobile platforms
    switch (defaultTargetPlatform) {
      case TargetPlatform.android:
        return '10.0.2.2';  // Android Emulator -> host machine
      case TargetPlatform.iOS:
        return 'localhost';  // iOS Simulator shares host network
      default:
        return 'localhost';  // Desktop platforms
    }
  }
  
  // API Gateway Configuration - CORRECT PORT: 8081 (8080 is used by Oracle TNS Listener)
  static const int apiPort = 8081;
  static String get baseUrl => 'http://$baseHost:$apiPort';
  
  // API Endpoints
  static String get healthEndpoint => '$baseUrl/api/health';
  static String get uploadEndpoint => '$baseUrl/api/upload';
  static String get documentsEndpoint => '$baseUrl/api/documents';
  static String documentByIdEndpoint(String id) => '$baseUrl/api/documents/$id';
  
  // Image Processing Service (for Phase 2 - UDP/TCP)
  static const int udpPort = 8888;  // Real-time edge detection preview
  static const int tcpPort = 9999;  // Direct image processing
  
  // Timeouts
  static const Duration connectionTimeout = Duration(seconds: 30);
  static const Duration receiveTimeout = Duration(seconds: 60);
  
  // Debug mode - set to false in production
  static const bool debugMode = true;
  
  /// Helper method to print configuration for debugging
  static void printConfig() {
    if (debugMode) {
      print('╔════════════════════════════════════════════════════════════╗');
      print('║           Smart Document Scanner - API Config              ║');
      print('╠════════════════════════════════════════════════════════════╣');
      print('║ Base URL: $baseUrl');
      print('║ Health: $healthEndpoint');
      print('║ Upload: $uploadEndpoint');
      print('║ Documents: $documentsEndpoint');
      print('║ UDP Port: $udpPort (edge detection)');
      print('║ TCP Port: $tcpPort (direct processing)');
      print('╚════════════════════════════════════════════════════════════╝');
    }
  }
}
