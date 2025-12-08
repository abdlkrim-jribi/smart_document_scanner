import 'dart:convert';

/// Document model representing a scanned document from the storage service.
/// 
/// This model corresponds to the JSON response from:
/// - GET /api/documents (list of documents)
/// - GET /api/documents/{id} (single document details)
class Document {
  final String id;
  final String? text;
  final String imagePath;
  final String? metadata;
  final DateTime timestamp;

  Document({
    required this.id,
    this.text,
    required this.imagePath,
    this.metadata,
    required this.timestamp,
  });

  /// Creates a Document from JSON map.
  /// Handles the backend response format.
  factory Document.fromJson(Map<String, dynamic> json) {
    return Document(
      id: json['id'] as String,
      text: json['text'] as String?,
      imagePath: json['imagePath'] as String,
      metadata: json['metadata'] as String?,
      timestamp: DateTime.parse(json['timestamp'] as String),
    );
  }

  /// Converts Document to JSON map.
  Map<String, dynamic> toJson() {
    return {
      'id': id,
      'text': text,
      'imagePath': imagePath,
      'metadata': metadata,
      'timestamp': timestamp.toIso8601String(),
    };
  }

  /// Parses the metadata JSON string to extract NLP analysis results.
  /// Returns null if metadata is null or invalid JSON.
  NlpAnalysis? get nlpAnalysis {
    if (metadata == null || metadata!.isEmpty) return null;
    try {
      final Map<String, dynamic> parsed = jsonDecode(metadata!);
      return NlpAnalysis.fromJson(parsed);
    } catch (e) {
      print('Error parsing NLP metadata: $e');
      return null;
    }
  }

  /// Extracts the translation prefix from the text if present.
  /// Returns the target language (e.g., "FR", "ES", "DE").
  String? get translationLanguage {
    if (text == null) return null;
    final regex = RegExp(r'\[TRANSLATED to (\w+)\]');
    final match = regex.firstMatch(text!);
    return match?.group(1);
  }

  /// Returns the text without the translation prefix.
  String? get cleanText {
    if (text == null) return null;
    return text!.replaceAll(RegExp(r'\[TRANSLATED to \w+\]\s*'), '');
  }

  @override
  String toString() {
    return 'Document(id: $id, imagePath: $imagePath, timestamp: $timestamp)';
  }
}

/// NLP Analysis result extracted from document metadata.
class NlpAnalysis {
  final String? documentType;
  final Map<String, String> fields;

  NlpAnalysis({
    this.documentType,
    required this.fields,
  });

  factory NlpAnalysis.fromJson(Map<String, dynamic> json) {
    final fieldsMap = <String, String>{};
    
    if (json['fields'] != null && json['fields'] is Map) {
      final rawFields = json['fields'] as Map;
      rawFields.forEach((key, value) {
        fieldsMap[key.toString()] = value?.toString() ?? '';
      });
    }

    return NlpAnalysis(
      documentType: json['type'] as String?,
      fields: fieldsMap,
    );
  }

  /// Returns true if any fields were extracted.
  bool get hasFields => fields.isNotEmpty;

  /// Common field getters for convenience.
  String? get date => fields['date'];
  String? get amount => fields['amount'];
  String? get currency => fields['currency'];
  String? get email => fields['email'];
  String? get phone => fields['phone'];
  String? get invoiceNumber => fields['invoiceNumber'];

  @override
  String toString() {
    return 'NlpAnalysis(type: $documentType, fields: $fields)';
  }
}
