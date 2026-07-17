import 'dart:convert';
import 'dart:async';
import 'dart:io';

import 'package:http/http.dart' as http;

import '../config/environment.dart';
import '../storage/session_storage.dart';
import 'api_exception.dart';

class ApiClient {
  ApiClient({
    required SessionStorage sessionStorage,
    FutureOr<void> Function()? onUnauthorized,
    http.Client? httpClient,
  }) : _sessionStorage = sessionStorage,
       _onUnauthorized = onUnauthorized,
       _httpClient = httpClient ?? http.Client();

  final SessionStorage _sessionStorage;
  final FutureOr<void> Function()? _onUnauthorized;
  final http.Client _httpClient;
  static const _timeout = Duration(seconds: 12);

  Future<dynamic> get(String path) => _request('GET', path);

  Future<dynamic> post(String path, {Map<String, dynamic>? body}) {
    return _request('POST', path, body: body);
  }

  Future<dynamic> put(String path, {Map<String, dynamic>? body}) {
    return _request('PUT', path, body: body);
  }

  Future<dynamic> delete(String path) => _request('DELETE', path);

  Future<dynamic> _request(
    String method,
    String path, {
    Map<String, dynamic>? body,
  }) async {
    final uri = Uri.parse('${Environment.apiBaseUrl}$path');
    final token = await _sessionStorage.getToken();
    final headers = <String, String>{
      HttpHeaders.acceptHeader: 'application/json',
      HttpHeaders.contentTypeHeader: 'application/json',
      if (token != null && token.isNotEmpty)
        HttpHeaders.authorizationHeader: 'Bearer $token',
    };

    try {
      final response = switch (method) {
        'GET' => await _httpClient.get(uri, headers: headers).timeout(_timeout),
        'POST' =>
          await _httpClient
              .post(uri, headers: headers, body: jsonEncode(body ?? {}))
              .timeout(_timeout),
        'PUT' =>
          await _httpClient
              .put(uri, headers: headers, body: jsonEncode(body ?? {}))
              .timeout(_timeout),
        'DELETE' =>
          await _httpClient.delete(uri, headers: headers).timeout(_timeout),
        _ => throw ApiException('Metodo HTTP no soportado: $method'),
      };

      return await _handleResponse(response);
    } on SocketException {
      throw const ApiException('No se pudo conectar con la API REST.');
    } on TimeoutException {
      throw const ApiException(
        'La API no respondio a tiempo. Verifica la URL, la red o el puerto 8082.',
      );
    } on FormatException {
      throw const ApiException('La API devolvio una respuesta no valida.');
    }
  }

  Future<dynamic> _handleResponse(http.Response response) async {
    final decoded = response.body.isEmpty
        ? null
        : jsonDecode(utf8.decode(response.bodyBytes));
    final success = decoded is Map<String, dynamic>
        ? decoded['success'] == true
        : false;
    final message = decoded is Map<String, dynamic>
        ? decoded['message']?.toString()
        : null;
    final data = decoded is Map<String, dynamic> ? decoded['data'] : null;

    if (response.statusCode == 401) {
      await _onUnauthorized?.call();
      throw ApiException(
        message ?? 'Sesion expirada. Inicia sesion nuevamente.',
        statusCode: 401,
      );
    }
    if (response.statusCode == 403) {
      throw ApiException(
        message ?? 'No tienes permiso para esta accion.',
        statusCode: 403,
      );
    }
    if (response.statusCode < 200 || response.statusCode >= 300 || !success) {
      throw ApiException(
        message ?? 'Error de API.',
        statusCode: response.statusCode,
      );
    }

    return data;
  }
}
