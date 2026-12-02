
import 'dart:convert';
import 'package:http/http.dart' as http;

class ApiService {
  static const String baseUrl = 'http://localhost:8080/api';

  static Future<Map<String, dynamic>> post(
    String endpoint,
    Map<String, dynamic> data,
  ) async {
    final response = await http.post(
      Uri.parse('$baseUrl$endpoint'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(data),
    );

    final result = jsonDecode(response.body);

    if (response.statusCode >= 200 && response.statusCode < 300) {
      return Map<String, dynamic>.from(result);
    }

    throw Exception(result['message'] ?? 'Request failed');
  }

  static Future<dynamic> get(String endpoint) async {
    final response = await http.get(
      Uri.parse('$baseUrl$endpoint'),
    );

    final result = jsonDecode(response.body);

    if (response.statusCode >= 200 && response.statusCode < 300) {
      return result;
    }

    throw Exception(
      result is Map ? result['message'] ?? 'Request failed' : 'Request failed',
    );
  }

  static Future<Map<String, dynamic>> put(
    String endpoint,
    Map<String, dynamic> data,
  ) async {
    final response = await http.put(
      Uri.parse('$baseUrl$endpoint'),
      headers: {'Content-Type': 'application/json'},
      body: jsonEncode(data),
    );

    final result = jsonDecode(response.body);

    if (response.statusCode >= 200 && response.statusCode < 300) {
      return Map<String, dynamic>.from(result);
    }

    throw Exception(result['message'] ?? 'Request failed');
  }

  static Future<void> delete(String endpoint) async {
    final response = await http.delete(
      Uri.parse('$baseUrl$endpoint'),
    );

    if (response.statusCode < 200 || response.statusCode >= 300) {
      throw Exception('Delete request failed');
    }
  }

  static Future<Map<String, dynamic>> patch(String endpoint) async {
    final response = await http.patch(
      Uri.parse('$baseUrl$endpoint'),
    );

    final result = jsonDecode(response.body);

    if (response.statusCode >= 200 && response.statusCode < 300) {
      return Map<String, dynamic>.from(result);
    }

    throw Exception(result['message'] ?? 'Request failed');
  }
}
