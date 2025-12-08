/// Upload result model representing the response from POST /api/upload.
/// 
/// The backend returns:
/// {
///   "status": "success",
///   "imagePath": "/tmp/scanner/processed_1733453678123.jpg",
///   "ocrResult": "[TRANSLATED to FR] Invoice #INV-2025-001..."
/// }
class UploadResult {
  final String status;
  final String imagePath;
  final String ocrResult;

  UploadResult({
    required this.status,
    required this.imagePath,
    required this.ocrResult,
  });

  /// Creates UploadResult from JSON response.
  factory UploadResult.fromJson(Map<String, dynamic> json) {
    return UploadResult(
      status: json['status'] as String? ?? 'unknown',
      imagePath: json['imagePath'] as String? ?? '',
      ocrResult: json['ocrResult'] as String? ?? '',
    );
  }

  /// Returns true if the upload was successful.
  bool get isSuccess => status.toLowerCase() == 'success';

  /// Extracts the translation language from OCR result if present.
  String? get translationLanguage {
    final regex = RegExp(r'\[TRANSLATED to (\w+)\]');
    final match = regex.firstMatch(ocrResult);
    return match?.group(1);
  }

  /// Returns the OCR text without translation prefix.
  String get cleanOcrResult {
    return ocrResult.replaceAll(RegExp(r'\[TRANSLATED to \w+\]\s*'), '');
  }

  /// Checks if translation was applied.
  bool get hasTranslation => translationLanguage != null;

  @override
  String toString() {
    return 'UploadResult(status: $status, imagePath: $imagePath, ocrResult: ${ocrResult.substring(0, ocrResult.length > 50 ? 50 : ocrResult.length)}...)';
  }
}

/// Error response model for handling API errors.
class ApiError {
  final String status;
  final String message;

  ApiError({
    required this.status,
    required this.message,
  });

  factory ApiError.fromJson(Map<String, dynamic> json) {
    return ApiError(
      status: json['status'] as String? ?? 'error',
      message: json['message'] as String? ?? 'Unknown error occurred',
    );
  }

  @override
  String toString() => 'ApiError: $message';
}
