import 'package:image_picker/image_picker.dart';
import 'package:flutter/material.dart';
import '../models/document_model.dart';
import '../models/upload_result_model.dart';
import '../services/api_service.dart';

/// Processing state enum for upload workflow
enum ProcessingState {
  idle,
  uploading,
  processing,
  extractingText,
  translating,
  analyzing,
  saving,
  completed,
  error,
}

/// Document Provider - Manages document state throughout the app.
/// 
/// Uses ChangeNotifier for Provider-based state management.
/// Handles:
/// - API health status
/// - Document upload and processing
/// - Documents list
/// - Current document selection
class DocumentProvider extends ChangeNotifier {
  final ApiService _apiService = ApiService();

  // ========== State Variables ==========
  
  /// API health status
  bool _isApiHealthy = false;
  bool _isCheckingHealth = false;
  
  /// Documents list
  List<Document> _documents = [];
  bool _isLoadingDocuments = false;
  
  /// Current/selected document
  Document? _currentDocument;
  bool _isLoadingDocument = false;
  
  /// Upload state
  UploadResult? _lastUploadResult;
  ProcessingState _processingState = ProcessingState.idle;
  double _uploadProgress = 0.0;
  
  /// Error handling
  String? _errorMessage;

  // ========== Getters ==========
  
  bool get isApiHealthy => _isApiHealthy;
  bool get isCheckingHealth => _isCheckingHealth;
  
  List<Document> get documents => _documents;
  bool get isLoadingDocuments => _isLoadingDocuments;
  bool get hasDocuments => _documents.isNotEmpty;
  
  Document? get currentDocument => _currentDocument;
  bool get isLoadingDocument => _isLoadingDocument;
  
  UploadResult? get lastUploadResult => _lastUploadResult;
  ProcessingState get processingState => _processingState;
  double get uploadProgress => _uploadProgress;
  bool get isProcessing => _processingState != ProcessingState.idle && 
                           _processingState != ProcessingState.completed &&
                           _processingState != ProcessingState.error;
  
  String? get errorMessage => _errorMessage;
  bool get hasError => _errorMessage != null;

  // ========== API Health ==========
  
  /// Check if the API Gateway is healthy and reachable.
  Future<bool> checkApiHealth() async {
    _isCheckingHealth = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _isApiHealthy = await _apiService.checkHealth();
    } catch (e) {
      _isApiHealthy = false;
      _errorMessage = 'Cannot connect to server. Please check if backend is running.';
    }

    _isCheckingHealth = false;
    notifyListeners();
    
    return _isApiHealthy;
  }

  // ========== Document Upload ==========
  
  /// Upload a document image for processing.
  /// 
  /// This triggers the complete backend pipeline:
  /// Upload → Image Processing → OCR → Translation → NLP → Storage
  Future<UploadResult?> uploadDocument(XFile imageFile) async {
    _processingState = ProcessingState.uploading;
    _uploadProgress = 0.0;
    _errorMessage = null;
    _lastUploadResult = null;
    notifyListeners();

    try {
      // Simulate progress stages for better UX
      // The actual processing happens on the backend
      _updateProcessingState(ProcessingState.uploading, 0.1);
      
      final result = await _apiService.uploadDocument(
        imageFile,
        onProgress: (progress) {
          _uploadProgress = progress * 0.3; // Upload is ~30% of total progress
          notifyListeners();
        },
      );

      // Simulate processing stages (backend does this, but we show progress)
      _updateProcessingState(ProcessingState.processing, 0.4);
      await Future.delayed(const Duration(milliseconds: 300));
      
      _updateProcessingState(ProcessingState.extractingText, 0.5);
      await Future.delayed(const Duration(milliseconds: 200));
      
      _updateProcessingState(ProcessingState.translating, 0.7);
      await Future.delayed(const Duration(milliseconds: 200));
      
      _updateProcessingState(ProcessingState.analyzing, 0.85);
      await Future.delayed(const Duration(milliseconds: 200));
      
      _updateProcessingState(ProcessingState.saving, 0.95);
      await Future.delayed(const Duration(milliseconds: 100));

      _lastUploadResult = result;
      _processingState = ProcessingState.completed;
      _uploadProgress = 1.0;
      notifyListeners();

      // Refresh documents list after successful upload
      await fetchDocuments();

      return result;
    } catch (e) {
      _processingState = ProcessingState.error;
      _errorMessage = e.toString().replaceAll('ApiException: ', '');
      notifyListeners();
      return null;
    }
  }

  void _updateProcessingState(ProcessingState state, double progress) {
    _processingState = state;
    _uploadProgress = progress;
    notifyListeners();
  }

  /// Reset the processing state.
  void resetProcessingState() {
    _processingState = ProcessingState.idle;
    _uploadProgress = 0.0;
    _lastUploadResult = null;
    _errorMessage = null;
    notifyListeners();
  }

  // ========== Documents List ==========
  
  /// Fetch all documents from storage.
  Future<void> fetchDocuments() async {
    _isLoadingDocuments = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _documents = await _apiService.listDocuments();
      // Sort by timestamp, newest first
      _documents.sort((a, b) => b.timestamp.compareTo(a.timestamp));
    } catch (e) {
      _errorMessage = e.toString().replaceAll('ApiException: ', '');
      _documents = [];
    }

    _isLoadingDocuments = false;
    notifyListeners();
  }

  /// Fetch a specific document by ID.
  Future<Document?> fetchDocument(String id) async {
    _isLoadingDocument = true;
    _errorMessage = null;
    notifyListeners();

    try {
      _currentDocument = await _apiService.getDocument(id);
    } catch (e) {
      _errorMessage = e.toString().replaceAll('ApiException: ', '');
      _currentDocument = null;
    }

    _isLoadingDocument = false;
    notifyListeners();
    
    return _currentDocument;
  }

  /// Set the current document without fetching.
  void setCurrentDocument(Document? document) {
    _currentDocument = document;
    notifyListeners();
  }

  // ========== Error Handling ==========
  
  /// Clear the current error message.
  void clearError() {
    _errorMessage = null;
    notifyListeners();
  }

  // ========== Cleanup ==========
  
  @override
  void dispose() {
    _apiService.dispose();
    super.dispose();
  }
}

/// Extension to get human-readable processing state descriptions
extension ProcessingStateExtension on ProcessingState {
  String get displayName {
    switch (this) {
      case ProcessingState.idle:
        return 'Ready';
      case ProcessingState.uploading:
        return 'Uploading image...';
      case ProcessingState.processing:
        return 'Processing image...';
      case ProcessingState.extractingText:
        return 'Extracting text (OCR)...';
      case ProcessingState.translating:
        return 'Translating text...';
      case ProcessingState.analyzing:
        return 'Analyzing document (NLP)...';
      case ProcessingState.saving:
        return 'Saving to storage...';
      case ProcessingState.completed:
        return 'Completed!';
      case ProcessingState.error:
        return 'Error occurred';
    }
  }

  IconData get icon {
    switch (this) {
      case ProcessingState.idle:
        return Icons.hourglass_empty;
      case ProcessingState.uploading:
        return Icons.cloud_upload;
      case ProcessingState.processing:
        return Icons.image;
      case ProcessingState.extractingText:
        return Icons.text_fields;
      case ProcessingState.translating:
        return Icons.translate;
      case ProcessingState.analyzing:
        return Icons.analytics;
      case ProcessingState.saving:
        return Icons.save;
      case ProcessingState.completed:
        return Icons.check_circle;
      case ProcessingState.error:
        return Icons.error;
    }
  }
}
