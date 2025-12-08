import 'dart:io' show File;
import 'package:flutter/foundation.dart' show kIsWeb;
import 'package:flutter/material.dart';
import 'package:flutter_spinkit/flutter_spinkit.dart';
import 'package:image_picker/image_picker.dart';
import 'package:provider/provider.dart';
import '../providers/document_provider.dart';
import 'result_screen.dart';

/// Processing Screen - Shows upload progress and processing stages.
/// 
/// Displays animated progress through the processing pipeline:
/// Upload → Image Processing → OCR → Translation → NLP → Storage
class ProcessingScreen extends StatefulWidget {
  final XFile imageFile;

  const ProcessingScreen({
    super.key,
    required this.imageFile,
  });

  @override
  State<ProcessingScreen> createState() => _ProcessingScreenState();
}

class _ProcessingScreenState extends State<ProcessingScreen> {
  @override
  void initState() {
    super.initState();
    // Start upload when screen loads
    WidgetsBinding.instance.addPostFrameCallback((_) {
      _startUpload();
    });
  }

  Future<void> _startUpload() async {
    final provider = context.read<DocumentProvider>();
    final result = await provider.uploadDocument(widget.imageFile);

    if (mounted) {
      if (result != null) {
        // Success - navigate to results
        Navigator.pushReplacement(
          context,
          MaterialPageRoute(
            builder: (_) => ResultScreen(uploadResult: result),
          ),
        );
      }
      // Error is handled by the UI below
    }
  }

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Scaffold(
      body: SafeArea(
        child: Consumer<DocumentProvider>(
          builder: (context, provider, _) {
            // Error state
            if (provider.processingState == ProcessingState.error) {
              return _buildErrorState(context, provider);
            }

            return Column(
              children: [
                // Image preview (smaller at top)
                Container(
                  height: 200,
                  margin: const EdgeInsets.all(24),
                  decoration: BoxDecoration(
                    borderRadius: BorderRadius.circular(16),
                    boxShadow: [
                      BoxShadow(
                        color: Colors.black.withOpacity(0.1),
                        blurRadius: 10,
                        offset: const Offset(0, 4),
                      ),
                    ],
                  ),
                  clipBehavior: Clip.antiAlias,
                  child: kIsWeb
                      ? Image.network(
                          widget.imageFile.path,
                          fit: BoxFit.cover,
                          width: double.infinity,
                          errorBuilder: (context, error, stackTrace) {
                            return Center(
                              child: Icon(Icons.image, size: 64, color: Colors.grey),
                            );
                          },
                        )
                      : Image.file(
                          File(widget.imageFile.path),
                          fit: BoxFit.cover,
                          width: double.infinity,
                        ),
                ),

                const Spacer(),

                // Processing animation
                SpinKitWave(
                  color: colorScheme.primary,
                  size: 50,
                ),

                const SizedBox(height: 32),

                // Current stage text
                Text(
                  provider.processingState.displayName,
                  style: theme.textTheme.headlineSmall?.copyWith(
                    fontWeight: FontWeight.bold,
                  ),
                ),

                const SizedBox(height: 16),

                // Progress bar
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 48),
                  child: Column(
                    children: [
                      ClipRRect(
                        borderRadius: BorderRadius.circular(8),
                        child: LinearProgressIndicator(
                          value: provider.uploadProgress,
                          backgroundColor: colorScheme.surfaceContainerHighest,
                          minHeight: 8,
                        ),
                      ),
                      const SizedBox(height: 8),
                      Text(
                        '${(provider.uploadProgress * 100).toInt()}%',
                        style: theme.textTheme.bodySmall?.copyWith(
                          color: colorScheme.onSurfaceVariant,
                        ),
                      ),
                    ],
                  ),
                ),

                const SizedBox(height: 32),

                // Processing stages list
                Padding(
                  padding: const EdgeInsets.symmetric(horizontal: 32),
                  child: Column(
                    children: [
                      _ProcessingStageItem(
                        stage: ProcessingState.uploading,
                        currentStage: provider.processingState,
                      ),
                      _ProcessingStageItem(
                        stage: ProcessingState.processing,
                        currentStage: provider.processingState,
                      ),
                      _ProcessingStageItem(
                        stage: ProcessingState.extractingText,
                        currentStage: provider.processingState,
                      ),
                      _ProcessingStageItem(
                        stage: ProcessingState.translating,
                        currentStage: provider.processingState,
                      ),
                      _ProcessingStageItem(
                        stage: ProcessingState.analyzing,
                        currentStage: provider.processingState,
                      ),
                      _ProcessingStageItem(
                        stage: ProcessingState.saving,
                        currentStage: provider.processingState,
                      ),
                    ],
                  ),
                ),

                const Spacer(flex: 2),
              ],
            );
          },
        ),
      ),
    );
  }

  Widget _buildErrorState(BuildContext context, DocumentProvider provider) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;

    return Padding(
      padding: const EdgeInsets.all(32),
      child: Column(
        mainAxisAlignment: MainAxisAlignment.center,
        children: [
          // Error icon
          Container(
            padding: const EdgeInsets.all(24),
            decoration: BoxDecoration(
              color: colorScheme.errorContainer,
              shape: BoxShape.circle,
            ),
            child: Icon(
              Icons.error_outline,
              size: 64,
              color: colorScheme.error,
            ),
          ),

          const SizedBox(height: 32),

          Text(
            'Processing Failed',
            style: theme.textTheme.headlineSmall?.copyWith(
              fontWeight: FontWeight.bold,
            ),
          ),

          const SizedBox(height: 16),

          Text(
            provider.errorMessage ?? 'An unknown error occurred',
            textAlign: TextAlign.center,
            style: theme.textTheme.bodyLarge?.copyWith(
              color: colorScheme.onSurfaceVariant,
            ),
          ),

          const SizedBox(height: 32),

          Row(
            mainAxisAlignment: MainAxisAlignment.center,
            children: [
              OutlinedButton.icon(
                onPressed: () {
                  provider.resetProcessingState();
                  Navigator.pop(context);
                },
                icon: const Icon(Icons.arrow_back),
                label: const Text('Go Back'),
              ),
              const SizedBox(width: 16),
              ElevatedButton.icon(
                onPressed: () {
                  provider.resetProcessingState();
                  _startUpload();
                },
                icon: const Icon(Icons.refresh),
                label: const Text('Retry'),
              ),
            ],
          ),
        ],
      ),
    );
  }
}

/// Widget for displaying a processing stage item.
class _ProcessingStageItem extends StatelessWidget {
  final ProcessingState stage;
  final ProcessingState currentStage;

  const _ProcessingStageItem({
    required this.stage,
    required this.currentStage,
  });

  @override
  Widget build(BuildContext context) {
    final theme = Theme.of(context);
    final colorScheme = theme.colorScheme;
    
    final stageOrder = ProcessingState.values.indexOf(stage);
    final currentOrder = ProcessingState.values.indexOf(currentStage);
    
    final bool isCompleted = currentOrder > stageOrder;
    final bool isCurrent = currentStage == stage;
    final bool isPending = currentOrder < stageOrder;

    Color iconColor;
    Color textColor;
    IconData icon;

    if (isCompleted) {
      iconColor = Colors.green;
      textColor = colorScheme.onSurface;
      icon = Icons.check_circle;
    } else if (isCurrent) {
      iconColor = colorScheme.primary;
      textColor = colorScheme.primary;
      icon = stage.icon;
    } else {
      iconColor = colorScheme.outline;
      textColor = colorScheme.outline;
      icon = stage.icon;
    }

    return Padding(
      padding: const EdgeInsets.symmetric(vertical: 4),
      child: Row(
        children: [
          if (isCurrent)
            SizedBox(
              width: 20,
              height: 20,
              child: CircularProgressIndicator(
                strokeWidth: 2,
                color: iconColor,
              ),
            )
          else
            Icon(icon, size: 20, color: iconColor),
          const SizedBox(width: 12),
          Text(
            stage.displayName.replaceAll('...', ''),
            style: theme.textTheme.bodyMedium?.copyWith(
              color: textColor,
              fontWeight: isCurrent ? FontWeight.bold : FontWeight.normal,
            ),
          ),
          if (isCompleted) ...[
            const Spacer(),
            Icon(Icons.check, size: 16, color: Colors.green),
          ],
        ],
      ),
    );
  }
}
