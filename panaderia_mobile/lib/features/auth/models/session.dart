import 'permission.dart';
import 'role.dart';
import 'user.dart';

class Session {
  const Session({
    required this.token,
    required this.user,
    required this.roles,
    required this.permissions,
  });

  final String token;
  final User user;
  final List<Role> roles;
  final List<Permission> permissions;

  factory Session.fromJson(Map<String, dynamic> json) {
    return Session(
      token: json['token']?.toString() ?? '',
      user: User.fromJson((json['usuario'] ?? json['user'] ?? <String, dynamic>{}) as Map<String, dynamic>),
      roles: _parseList(json['roles'], Role.fromJson),
      permissions: _parseList(json['permisos'] ?? json['permissions'], Permission.fromJson),
    );
  }

  Map<String, dynamic> toJson() => {
        'token': token,
        'usuario': user.toJson(),
        'roles': roles.map((role) => role.toJson()).toList(),
        'permisos': permissions.map((permission) => permission.toJson()).toList(),
      };

  static List<T> _parseList<T>(Object? value, T Function(Map<String, dynamic>) mapper) {
    if (value is! List) return <T>[];
    return value.whereType<Map<String, dynamic>>().map(mapper).toList();
  }
}
