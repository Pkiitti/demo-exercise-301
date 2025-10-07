// lib/api_service.dart

import 'package:http/http.dart' as http;
import 'dart:convert';
import 'device_model.dart';

class ApiService {
  // !!! THAY ĐỊA CHỈ IP CỦA BẠN VÀO ĐÂY !!!
  static const String _baseUrl = 'http://10.0.2.2:8080/api';

  // Hàm lấy danh sách tất cả thiết bị
  static Future<List<Device>> fetchDevices() async {
    final response = await http.get(Uri.parse('$_baseUrl/devices'));

    if (response.statusCode == 200) {
      // Nếu server trả về OK, parse JSON
      final List<dynamic> data = json.decode(utf8.decode(response.bodyBytes));
      return data.map((json) => Device.fromJson(json)).toList();
    } else {
      // Nếu có lỗi, ném ra một exception
      throw Exception('Failed to load devices');
    }
  }

  // Hàm gửi lệnh bật/tắt thiết bị
  static Future<void> toggleDevice(String deviceId) async {
    final response = await http.post(
      Uri.parse('$_baseUrl/devices/$deviceId/toggle'),
    );

    if (response.statusCode != 200) {
      throw Exception('Failed to toggle device');
    }
  }
}
