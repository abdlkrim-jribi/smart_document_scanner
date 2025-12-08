import 'dart:convert';
import 'dart:typed_data';
import 'package:http/http.dart' as http;
import 'package:image_picker/image_picker.dart';
import '../config/api_config.dart';
import '../models/document_model.dart';
import '../models/upload_result_model.dart';

/// API Service for communicating with the Smart Document Scanner backend.
/// 
/// This service handles all HTTP/REST communication with the API Gateway.
/// All endpoints return JSON responses that are parsed into model objects.
class ApiService {
  // Singleton pattern for API service
  static final ApiService _instance = ApiService._internal();
  factory ApiService() => _instance;
  ApiService._internal();

  final http.Client _client = http.Client();

  /// Checks the health status of the API Gateway.
  /// 
  /// Returns true if the backend is healthy and reachable.
  /// Throws [ApiException] if the request fails.
  Future<bool> checkHealth() async {
    try {
      if (ApiConfig.debugMode) {
        print('🔍 Checking API health: ${ApiConfig.healthEndpoint}');
      }

      final response = await _client
          .get(Uri.parse(ApiConfig.healthEndpoint))
          .timeout(ApiConfig.connectionTimeout);

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        final isUp = data['status'] == 'UP';
        
        if (ApiConfig.debugMode) {
          print('✅ API Health: ${isUp ? "UP" : "DOWN"}');
        }
        
        return isUp;
      }
      
      return false;
    } catch (e) {
      if (ApiConfig.debugMode) {
        print('❌ Health check failed: $e');
      }
      throw ApiException('Failed to connect to API Gateway: $e');
    }
  }

  /// Uploads a document image for processing.
  /// 
  /// The image goes through the complete backend pipeline:
  /// Image → Image Processing → OCR → Translation → NLP → Storage
  /// 
  /// [imageFile] - The XFile from image_picker (works on web and mobile)
  /// [onProgress] - Optional callback for upload progress (0.0 to 1.0)
  /// 
  /// Returns [UploadResult] containing the OCR text and processed image path.
  /// Throws [ApiException] if the upload fails.
  Future<UploadResult> uploadDocument(
    XFile imageFile, {
    Function(double)? onProgress,
  }) async {
    try {
      // Read file as bytes (works on both web and mobile)
      final Uint8List bytes = await imageFile.readAsBytes();
      
      if (ApiConfig.debugMode) {
        print('📤 Uploading document: ${imageFile.name}');
        print('   Size: ${bytes.length} bytes');
      }

      // Create multipart request
      final request = http.MultipartRequest(
        'POST',
        Uri.parse(ApiConfig.uploadEndpoint),
      );

      // Add the image file using bytes (web-compatible)
      request.files.add(
        http.MultipartFile.fromBytes(
          'file',
          bytes,
          filename: imageFile.name,
        ),
      );

      // Send the request
      final streamedResponse = await request.send().timeout(ApiConfig.receiveTimeout);

      // Read the response
      final response = await http.Response.fromStream(streamedResponse);

      if (ApiConfig.debugMode) {
        print('📥 Response status: ${response.statusCode}');
        print('📥 Response body: ${response.body}');
      }

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        
        // Check if it's an error response
        if (data['status'] == 'error') {
          throw ApiException(data['message'] ?? 'Upload failed');
        }
        
        return UploadResult.fromJson(data);
      } else {
        // Try to parse error message from response
        try {
          final errorData = jsonDecode(response.body);
          throw ApiException(errorData['message'] ?? 'Upload failed with status ${response.statusCode}');
        } catch (_) {
          throw ApiException('Upload failed with status ${response.statusCode}');
        }
      }
    } catch (e) {
      if (e is ApiException) rethrow;
      // Handle network errors (SocketException doesn't exist on web)
      final errorMsg = e.toString();
      if (errorMsg.contains('SocketException') || errorMsg.contains('ClientException')) {
        throw ApiException('Network error: Unable to connect to server');
      }
      throw ApiException('Upload failed: $e');
    }
  }

  /// Retrieves the list of all stored documents.
  /// 
  /// Returns a list of [Document] objects.
  /// Throws [ApiException] if the request fails.
  Future<List<Document>> listDocuments() async {
    try {
      if (ApiConfig.debugMode) {
        print('📋 Fetching documents list: ${ApiConfig.documentsEndpoint}');
      }

      final response = await _client
          .get(Uri.parse(ApiConfig.documentsEndpoint))
          .timeout(ApiConfig.connectionTimeout);

      if (ApiConfig.debugMode) {
        print('📥 Response status: ${response.statusCode}');
      }

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        
        // Check if it's an error response
        if (data['status'] == 'error') {
          throw ApiException(data['message'] ?? 'Failed to fetch documents');
        }

        // Parse documents array
        final List<dynamic> documentsJson = data['documents'] ?? [];
        final documents = documentsJson
            .map((json) => Document.fromJson(json as Map<String, dynamic>))
            .toList();

        if (ApiConfig.debugMode) {
          print('✅ Found ${documents.length} documents');
        }

        return documents;
      } else {
        throw ApiException('Failed to fetch documents: Status ${response.statusCode}');
      }
    } catch (e) {
      if (e is ApiException) rethrow;
      final errorMsg = e.toString();
      if (errorMsg.contains('SocketException') || errorMsg.contains('ClientException')) {
        throw ApiException('Network error: Unable to connect to server');
      }
      throw ApiException('Failed to fetch documents: $e');
    }
  }

  /// Retrieves a specific document by its ID.
  /// 
  /// [id] - The document UUID
  /// 
  /// Returns the [Document] with full details including text and metadata.
  /// Throws [ApiException] if the request fails or document not found.
  Future<Document> getDocument(String id) async {
    try {
      if (ApiConfig.debugMode) {
        print('🔍 Fetching document: $id');
      }

      final response = await _client
          .get(Uri.parse(ApiConfig.documentByIdEndpoint(id)))
          .timeout(ApiConfig.connectionTimeout);

      if (ApiConfig.debugMode) {
        print('📥 Response status: ${response.statusCode}');
      }

      if (response.statusCode == 200) {
        final data = jsonDecode(response.body);
        
        // Check if it's an error response
        if (data['status'] == 'error') {
          throw ApiException(data['message'] ?? 'Document not found');
        }

        return Document.fromJson(data);
      } else if (response.statusCode == 404) {
        throw ApiException('Document not found: $id');
      } else {
        throw ApiException('Failed to fetch document: Status ${response.statusCode}');
      }
    } catch (e) {
      if (e is ApiException) rethrow;
      final errorMsg = e.toString();
      if (errorMsg.contains('SocketException') || errorMsg.contains('ClientException')) {
        throw ApiException('Network error: Unable to connect to server');
      }
      throw ApiException('Failed to fetch document: $e');
    }
  }

  /// Closes the HTTP client. Call when the app is disposed.
  void dispose() {
    _client.close();
  }
}

/// Custom exception for API errors.
class ApiException implements Exception {
  final String message;
  
  ApiException(this.message);
  
  @override
  String toString() => 'ApiException: $message';
}
