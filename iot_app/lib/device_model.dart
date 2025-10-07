// lib/device_model.dart

class Device {
  final int id;
  final String deviceId;
  final String name;
  bool state;
  final double? temperature;
  final double? humidity;

  Device({
    required this.id,
    required this.deviceId,
    required this.name,
    required this.state,
    this.temperature,
    this.humidity,
  });

  // Hàm này giúp chuyển đổi từ JSON (dữ liệu API trả về) sang object Device
  factory Device.fromJson(Map<String, dynamic> json) {
    return Device(
      id: json['id'],
      deviceId: json['deviceId'],
      name: json['name'],
      state: json['state'],
      temperature: json['temperature']?.toDouble(),
      humidity: json['humidity']?.toDouble(),
    );
  }
}
