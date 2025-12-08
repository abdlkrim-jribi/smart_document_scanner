import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'config/api_config.dart';
import 'providers/document_provider.dart';
import 'screens/home_screen.dart';

/// Smart Document Scanner - Flutter Mobile Client
/// 
/// This app connects to the Smart Document Scanner backend to:
/// - Capture document images
/// - Process via OCR
/// - Translate text
/// - Analyze with NLP
/// - Store and retrieve documents

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  
  // Print API configuration for debugging
  ApiConfig.printConfig();
  
  runApp(const SmartDocumentScannerApp());
}

class SmartDocumentScannerApp extends StatelessWidget {
  const SmartDocumentScannerApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MultiProvider(
      providers: [
        ChangeNotifierProvider(create: (_) => DocumentProvider()),
      ],
      child: MaterialApp(
        title: 'Smart Document Scanner',
        debugShowCheckedModeBanner: false,
        
        // Material Design 3 Theme
        theme: ThemeData(
          useMaterial3: true,
          colorScheme: ColorScheme.fromSeed(
            seedColor: const Color(0xFF1E88E5), // Professional blue
            brightness: Brightness.light,
          ),
          appBarTheme: const AppBarTheme(
            centerTitle: true,
            elevation: 0,
          ),
          cardTheme: const CardThemeData(
            elevation: 2,
          ),
          elevatedButtonTheme: ElevatedButtonThemeData(
            style: ElevatedButton.styleFrom(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 12),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
            ),
          ),
          floatingActionButtonTheme: const FloatingActionButtonThemeData(
            elevation: 4,
          ),
        ),
        
        // Dark Theme
        darkTheme: ThemeData(
          useMaterial3: true,
          colorScheme: ColorScheme.fromSeed(
            seedColor: const Color(0xFF42A5F5), // Lighter blue for dark mode
            brightness: Brightness.dark,
          ),
          appBarTheme: const AppBarTheme(
            centerTitle: true,
            elevation: 0,
          ),
          cardTheme: const CardThemeData(
            elevation: 2,
          ),
          elevatedButtonTheme: ElevatedButtonThemeData(
            style: ElevatedButton.styleFrom(
              padding: const EdgeInsets.symmetric(horizontal: 24, vertical: 12),
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(12),
              ),
            ),
          ),
        ),
        
        themeMode: ThemeMode.system,
        
        home: const HomeScreen(),
      ),
    );
  }
}
