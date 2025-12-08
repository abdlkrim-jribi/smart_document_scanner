import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import '../models/upload_result_model.dart';

/// Result Screen - Displays OCR results and NLP analysis.
/// 
/// Shows:
/// - Extracted text
/// - Translation indicator
/// - NLP analysis (document type, extracted fields)
/// - Saved document info
class ResultScreen extends StatelessWidget {
  final UploadResult uploadResult;

  const ResultScreen({
    super.key,
    required this.uploadResult,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Scaffold(
      appBar: AppBar(
        title: const Text('Scan Results'),
        actions: [
          IconButton(
            onPressed: () => _shareResults(context),
            icon: const Icon(Icons.share),
            tooltip: 'Share',
          ),
        ],
      ),
      body: SingleChildScrollView(
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            // Success Header
            Container(
              width: double.infinity,
              padding: const EdgeInsets.all(24),
              decoration: BoxDecoration(
                gradient: LinearGradient(
                  begin: Alignment.topLeft,
                  end: Alignment.bottomRight,
                  colors: [
                    Colors.green.shade400,
                    Colors.green.shade600,
                  ],
                ),
              ),
              child: Column(
                children: [
                  Container(
                    padding: const EdgeInsets.all(16),
                    decoration: BoxDecoration(
                      color: Colors.white.withOpacity(0.2),
                      shape: BoxShape.circle,
                    ),
                    child: const Icon(
                      Icons.check_circle_outline,
                      size: 48,
                      color: Colors.white,
                    ),
                  ),
                  const SizedBox(height: 16),
                  Text(
                    'Document Processed Successfully!',
                    style: theme.textTheme.titleLarge?.copyWith(
                      color: Colors.white,
                      fontWeight: FontWeight.bold,
                    ),
                  ),
                  if (uploadResult.hasTranslation) ...[
                    const SizedBox(height: 8),
                    Container(
                      padding: const EdgeInsets.symmetric(
                        horizontal: 12,
                        vertical: 4,
                      ),
                      decoration: BoxDecoration(
                        color: Colors.white.withOpacity(0.2),
                        borderRadius: BorderRadius.circular(16),
                      ),
                      child: Row(
                        mainAxisSize: MainAxisSize.min,
                        children: [
                          const Icon(
                            Icons.translate,
                            size: 16,
                            color: Colors.white,
                          ),
                          const SizedBox(width: 4),
                          Text(
                            'Translated to ${uploadResult.translationLanguage}',
                            style: const TextStyle(color: Colors.white),
                          ),
                        ],
                      ),
                    ),
                  ],
                ],
              ),
            ),

            const SizedBox(height: 24),

            // OCR Result Section
            Padding(
              padding: const EdgeInsets.symmetric(horizontal: 16),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  // Extracted Text Card
                  _SectionCard(
                    title: 'Extracted Text',
                    icon: Icons.text_fields,
                    color: colorScheme.primary,
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        SelectableText(
                          uploadResult.cleanOcrResult,
                          style: theme.textTheme.bodyLarge?.copyWith(
                            height: 1.6,
                          ),
                        ),
                        const SizedBox(height: 16),
                        Row(
                          mainAxisAlignment: MainAxisAlignment.end,
                          children: [
                            TextButton.icon(
                              onPressed: () => _copyToClipboard(
                                context,
                                uploadResult.cleanOcrResult,
                              ),
                              icon: const Icon(Icons.copy, size: 18),
                              label: const Text('Copy'),
                            ),
                          ],
                        ),
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  // Document Info Card
                  _SectionCard(
                    title: 'Document Info',
                    icon: Icons.info_outline,
                    color: colorScheme.secondary,
                    child: Column(
                      children: [
                        _InfoRow(
                          label: 'Status',
                          value: uploadResult.status,
                          valueColor: Colors.green,
                        ),
                        const Divider(height: 24),
                        _InfoRow(
                          label: 'Image Path',
                          value: uploadResult.imagePath,
                        ),
                        if (uploadResult.hasTranslation) ...[
                          const Divider(height: 24),
                          _InfoRow(
                            label: 'Translation',
                            value: 'Translated to ${uploadResult.translationLanguage}',
                            valueColor: colorScheme.primary,
                          ),
                        ],
                      ],
                    ),
                  ),

                  const SizedBox(height: 16),

                  // NLP Analysis Placeholder
                  // In a real implementation, this would parse the OCR result
                  // to extract structured data
                  _buildNlpAnalysis(context),

                  const SizedBox(height: 32),
                ],
              ),
            ),
          ],
        ),
      ),
      
      // Bottom Actions
      bottomNavigationBar: SafeArea(
        child: Padding(
          padding: const EdgeInsets.all(16),
          child: Row(
            children: [
              Expanded(
                child: OutlinedButton.icon(
                  onPressed: () {
                    // Go back to camera for another scan
                    Navigator.popUntil(context, (route) => route.isFirst);
                  },
                  icon: const Icon(Icons.camera_alt),
                  label: const Text('Scan Another'),
                ),
              ),
              const SizedBox(width: 16),
              Expanded(
                child: ElevatedButton.icon(
                  onPressed: () {
                    // Return to home
                    Navigator.popUntil(context, (route) => route.isFirst);
                  },
                  icon: const Icon(Icons.home),
                  label: const Text('Done'),
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }

  Widget _buildNlpAnalysis(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    
    // Try to extract some common patterns from OCR result
    final text = uploadResult.ocrResult;
    final Map<String, String> extractedFields = {};

    // Extract email
    final emailRegex = RegExp(r'[\w.-]+@[\w.-]+\.\w+');
    final emailMatch = emailRegex.firstMatch(text);
    if (emailMatch != null) {
      extractedFields['Email'] = emailMatch.group(0)!;
    }

    // Extract phone numbers
    final phoneRegex = RegExp(r'[\+]?[\d\s\-\(\)]{10,}');
    final phoneMatch = phoneRegex.firstMatch(text);
    if (phoneMatch != null) {
      extractedFields['Phone'] = phoneMatch.group(0)!.trim();
    }

    // Extract dates
    final dateRegex = RegExp(r'\d{1,2}[\/\-\.]\d{1,2}[\/\-\.]\d{2,4}');
    final dateMatch = dateRegex.firstMatch(text);
    if (dateMatch != null) {
      extractedFields['Date'] = dateMatch.group(0)!;
    }

    // Extract amounts (with currency symbols)
    final amountRegex = RegExp(r'[\$€£¥][\d,]+\.?\d*|\d+,?\d*\.?\d*[\s]?[\$€£¥]');
    final amountMatch = amountRegex.firstMatch(text);
    if (amountMatch != null) {
      extractedFields['Amount'] = amountMatch.group(0)!;
    }

    // Extract invoice numbers
    final invoiceRegex = RegExp(r'(INV|Invoice|#)[\s\-\:]?(\d+[\-\w]*)', caseSensitive: false);
    final invoiceMatch = invoiceRegex.firstMatch(text);
    if (invoiceMatch != null) {
      extractedFields['Invoice Number'] = invoiceMatch.group(0)!;
    }

    // Determine document type based on content
    String documentType = 'Document';
    if (text.toLowerCase().contains('invoice')) {
      documentType = 'Invoice';
    } else if (text.toLowerCase().contains('receipt')) {
      documentType = 'Receipt';
    } else if (text.toLowerCase().contains('contract')) {
      documentType = 'Contract';
    } else if (text.toLowerCase().contains('letter')) {
      documentType = 'Letter';
    }

    return _SectionCard(
      title: 'NLP Analysis',
      icon: Icons.analytics,
      color: colorScheme.tertiary,
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          // Document Type
          Container(
            padding: const EdgeInsets.symmetric(horizontal: 12, vertical: 6),
            decoration: BoxDecoration(
              color: colorScheme.tertiaryContainer,
              borderRadius: BorderRadius.circular(8),
            ),
            child: Row(
              mainAxisSize: MainAxisSize.min,
              children: [
                Icon(
                  Icons.description,
                  size: 18,
                  color: colorScheme.onTertiaryContainer,
                ),
                const SizedBox(width: 8),
                Text(
                  'Type: $documentType',
                  style: theme.textTheme.labelLarge?.copyWith(
                    color: colorScheme.onTertiaryContainer,
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ],
            ),
          ),

          if (extractedFields.isNotEmpty) ...[
            const SizedBox(height: 16),
            Text(
              'Extracted Fields',
              style: theme.textTheme.titleSmall?.copyWith(
                fontWeight: FontWeight.bold,
              ),
            ),
            const SizedBox(height: 8),
            ...extractedFields.entries.map((entry) => Padding(
                  padding: const EdgeInsets.only(bottom: 8),
                  child: Row(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Container(
                        width: 100,
                        child: Text(
                          entry.key,
                          style: theme.textTheme.bodySmall?.copyWith(
                            color: colorScheme.onSurfaceVariant,
                          ),
                        ),
                      ),
                      Expanded(
                        child: Text(
                          entry.value,
                          style: theme.textTheme.bodyMedium?.copyWith(
                            fontWeight: FontWeight.w500,
                          ),
                        ),
                      ),
                    ],
                  ),
                )),
          ],

          if (extractedFields.isEmpty)
            Padding(
              padding: const EdgeInsets.symmetric(vertical: 8),
              child: Text(
                'No structured fields detected in this document.',
                style: theme.textTheme.bodySmall?.copyWith(
                  color: colorScheme.onSurfaceVariant,
                  fontStyle: FontStyle.italic,
                ),
              ),
            ),
        ],
      ),
    );
  }

  void _copyToClipboard(BuildContext context, String text) {
    Clipboard.setData(ClipboardData(text: text));
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Text copied to clipboard'),
        duration: Duration(seconds: 2),
      ),
    );
  }

  void _shareResults(BuildContext context) {
    // In a real app, implement sharing functionality
    ScaffoldMessenger.of(context).showSnackBar(
      const SnackBar(
        content: Text('Share functionality coming soon'),
        duration: Duration(seconds: 2),
      ),
    );
  }
}

/// Section card widget for organized content display.
class _SectionCard extends StatelessWidget {
  final String title;
  final IconData icon;
  final Color color;
  final Widget child;

  const _SectionCard({
    required this.title,
    required this.icon,
    required this.color,
    required this.child,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Card(
      child: Padding(
        padding: const EdgeInsets.all(16),
        child: Column(
          crossAxisAlignment: CrossAxisAlignment.start,
          children: [
            Row(
              children: [
                Container(
                  padding: const EdgeInsets.all(8),
                  decoration: BoxDecoration(
                    color: color.withOpacity(0.1),
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Icon(icon, color: color, size: 20),
                ),
                const SizedBox(width: 12),
                Text(
                  title,
                  style: theme.textTheme.titleMedium?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),
              ],
            ),
            const SizedBox(height: 16),
            child,
          ],
        ),
      ),
    );
  }
}

/// Info row widget for key-value display.
class _InfoRow extends StatelessWidget {
  final String label;
  final String value;
  final Color? valueColor;

  const _InfoRow({
    required this.label,
    required this.value,
    this.valueColor,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);

    return Row(
      crossAxisAlignment: CrossAxisAlignment.start,
      children: [
        SizedBox(
          width: 100,
          child: Text(
            label,
            style: theme.textTheme.bodyMedium?.copyWith(
              color: theme.colorScheme.onSurfaceVariant,
            ),
          ),
        ),
        Expanded(
          child: Text(
            value,
            style: theme.textTheme.bodyMedium?.copyWith(
              fontWeight: FontWeight.w500,
              color: valueColor,
            ),
          ),
        ),
      ],
    );
  }
}
