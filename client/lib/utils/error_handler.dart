/// Centralized error handling utilities for the Smart Document Scanner app.
/// 
/// Provides user-friendly error messages and consistent error handling patterns.

import 'dart:io';

/// Error handler class with static methods for consistent error handling.
class ErrorHandler {
  /// Converts various exception types to user-friendly messages.
  static String getUserMessage(dynamic error) {
    final message = error.toString();

    // Network errors
    if (error is SocketException || message.contains('SocketException')) {
      return 'Unable to connect to the server. Please check your network connection and ensure the backend is running.';
    }

    // Timeout errors
    if (message.contains('TimeoutException') || message.contains('timed out')) {
      return 'The request timed out. The server might be busy or unreachable.';
    }

    // Connection refused
    if (message.contains('Connection refused') || message.contains('ECONNREFUSED')) {
      return 'Connection refused. Please ensure the backend services are running.';
    }

    // File errors
    if (error is FileSystemException || message.contains('FileSystemException')) {
      return 'Error accessing the file. Please check file permissions.';
    }

    // Permission errors
    if (message.contains('Permission')) {
      return 'Permission denied. Please grant the required permissions in settings.';
    }

    // API errors (already formatted)
    if (message.contains('ApiException:')) {
      return message.replaceAll('ApiException: ', '');
    }

    // Format errors
    if (message.contains('FormatException')) {
      return 'Invalid response from server. Please try again.';
    }

    // Default: return the original message, cleaned up
    return message
        .replaceAll('Exception: ', '')
        .replaceAll('Error: ', '')
        .trim();
  }

  /// Parses HTTP status codes to user-friendly messages.
  static String getHttpStatusMessage(int statusCode) {
    switch (statusCode) {
      case 400:
        return 'Invalid request. Please check your input.';
      case 401:
        return 'Unauthorized. Please check your credentials.';
      case 403:
        return 'Access denied.';
      case 404:
        return 'Resource not found.';
      case 408:
        return 'Request timeout. Please try again.';
      case 413:
        return 'File too large. Please select a smaller image.';
      case 500:
        return 'Server error. Please try again later.';
      case 502:
        return 'Bad gateway. The server might be restarting.';
      case 503:
        return 'Service unavailable. Please try again later.';
      case 504:
        return 'Gateway timeout. The server is not responding.';
      default:
        return 'Error occurred (Status: $statusCode)';
    }
  }

  /// Gets an appropriate icon for the error type.
  static String getErrorIcon(dynamic error) {
    final message = error.toString().toLowerCase();
    
    if (message.contains('network') || message.contains('socket') || message.contains('connection')) {
      return '🌐';
    }
    if (message.contains('timeout')) {
      return '⏱️';
    }
    if (message.contains('permission')) {
      return '🔒';
    }
    if (message.contains('file')) {
      return '📁';
    }
    if (message.contains('server')) {
      return '🖥️';
    }
    return '❌';
  }

  /// Suggests recovery actions based on error type.
  static List<String> getRecoveryActions(dynamic error) {
    final message = error.toString().toLowerCase();
    final actions = <String>[];

    if (message.contains('connection') || message.contains('socket') || message.contains('network')) {
      actions.add('Check your internet connection');
      actions.add('Ensure the backend server is running');
      actions.add('Verify the server address in settings');
    }

    if (message.contains('timeout')) {
      actions.add('Try again later');
      actions.add('Check your network stability');
    }

    if (message.contains('permission')) {
      actions.add('Go to Settings and grant the required permissions');
    }

    if (message.contains('file') || message.contains('storage')) {
      actions.add('Check available storage space');
      actions.add('Try selecting a different image');
    }

    if (actions.isEmpty) {
      actions.add('Try again');
      actions.add('Contact support if the problem persists');
    }

    return actions;
  }
}
