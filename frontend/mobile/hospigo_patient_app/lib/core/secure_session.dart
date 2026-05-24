import 'package:flutter_secure_storage/flutter_secure_storage.dart';

class SecureSession {
  static const _accessTokenKey = 'hospigo.accessToken';
  static const _refreshTokenKey = 'hospigo.refreshToken';

  const SecureSession(this._storage);

  final FlutterSecureStorage _storage;

  Future<String?> accessToken() => _storage.read(key: _accessTokenKey);

  Future<void> saveTokens({required String accessToken, required String refreshToken}) async {
    await _storage.write(key: _accessTokenKey, value: accessToken);
    await _storage.write(key: _refreshTokenKey, value: refreshToken);
  }

  Future<void> clear() async {
    await _storage.delete(key: _accessTokenKey);
    await _storage.delete(key: _refreshTokenKey);
  }
}
