// lib/main.dart

import 'package:flutter/material.dart';
import 'dart:async';
import 'api_service.dart'; // <-- DÒNG BỊ THIẾU LÀ ĐÂY
import 'device_model.dart';

// ID của thiết bị chứa cảm biến (phải khớp với ID trong CSDL)
const String SENSOR_DEVICE_ID = 'esp32-phong-khach-01';

void main() => runApp(const MyApp());

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'IoT Control Panel',
      theme: ThemeData(
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      debugShowCheckedModeBanner: false,
      home: const IotControlScreen(),
    );
  }
}

class IotControlScreen extends StatefulWidget {
  const IotControlScreen({super.key});

  @override
  State<IotControlScreen> createState() => _IotControlScreenState();
}

class _IotControlScreenState extends State<IotControlScreen> {
  List<Device> _controllableDevices = [];
  Device? _sensorDevice;
  bool _isLoading = true;
  String? _errorMessage;
  Timer? _timer;

  @override
  void initState() {
    super.initState();
    _fetchData();
    // Tự động gọi lại API sau mỗi 5 giây
    _timer = Timer.periodic(
      const Duration(seconds: 5),
      (timer) => _fetchData(),
    );
  }

  @override
  void dispose() {
    _timer?.cancel(); // Dọn dẹp timer khi màn hình bị đóng
    super.dispose();
  }

  // Hàm lấy dữ liệu từ server và cập nhật UI
  Future<void> _fetchData() async {
    try {
      final allDevices = await ApiService.fetchDevices();

      final sensorIndex = allDevices.indexWhere(
        (d) => d.deviceId == SENSOR_DEVICE_ID,
      );

      setState(() {
        if (sensorIndex != -1) {
          _sensorDevice = allDevices[sensorIndex];
        }

        _controllableDevices = allDevices
            .where((d) => d.deviceId != SENSOR_DEVICE_ID)
            .toList();

        _isLoading = false;
        _errorMessage = null;
      });
    } catch (e) {
      setState(() {
        _errorMessage = e.toString();
        _isLoading = false;
      });
    }
  }

  // Hàm xử lý khi người dùng gạt công tắc
  Future<void> _handleToggle(Device device) async {
    setState(() {
      device.state = !device.state;
    });

    try {
      await ApiService.toggleDevice(device.deviceId);
    } catch (e) {
      setState(() {
        device.state = !device.state;
      });
      ScaffoldMessenger.of(context).showSnackBar(
        SnackBar(content: Text('Lỗi khi điều khiển ${device.name}')),
      );
    }
  }

  @override
  Widget build(BuildContext context) {
    return Scaffold(
      appBar: AppBar(
        title: const Text('IoT Control Panel'),
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
      ),
      body: _isLoading
          ? const Center(child: CircularProgressIndicator())
          : _errorMessage != null
          ? Center(
              child: Padding(
                padding: const EdgeInsets.all(16.0),
                child: Text(
                  'Đã xảy ra lỗi:\n$_errorMessage',
                  textAlign: TextAlign.center,
                ),
              ),
            )
          : RefreshIndicator(
              onRefresh: _fetchData,
              child: ListView(
                padding: const EdgeInsets.all(12.0),
                children: [
                  _buildSensorCard(),
                  const SizedBox(height: 16),
                  ..._buildDeviceList(),
                ],
              ),
            ),
    );
  }

  Widget _buildSensorCard() {
    return Card(
      elevation: 4,
      child: Padding(
        padding: const EdgeInsets.all(16.0),
        child: Column(
          children: [
            Text(
              'Trạng Thái Môi Trường',
              style: Theme.of(context).textTheme.headlineSmall,
            ),
            const SizedBox(height: 16),
            Row(
              mainAxisAlignment: MainAxisAlignment.spaceAround,
              children: [
                Text(
                  '🌡️ ${_sensorDevice?.temperature?.toStringAsFixed(1) ?? "--"}°C',
                  style: Theme.of(context).textTheme.titleLarge,
                ),
                Text(
                  '💧 ${_sensorDevice?.humidity?.toStringAsFixed(1) ?? "--"}%',
                  style: Theme.of(context).textTheme.titleLarge,
                ),
              ],
            ),
          ],
        ),
      ),
    );
  }

  List<Widget> _buildDeviceList() {
    return [
      Padding(
        padding: const EdgeInsets.symmetric(horizontal: 8.0, vertical: 8.0),
        child: Text(
          'Điều Khiển Thiết Bị',
          style: Theme.of(context).textTheme.headlineSmall,
        ),
      ),
      if (_controllableDevices.isEmpty && !_isLoading)
        const Center(child: Text("Không tìm thấy thiết bị nào.")),
      ..._controllableDevices.map(
        (device) => Card(
          child: ListTile(
            title: Text(
              device.name,
              style: const TextStyle(fontWeight: FontWeight.bold),
            ),
            trailing: Switch(
              value: device.state,
              onChanged: (value) => _handleToggle(device),
            ),
          ),
        ),
      ),
    ];
  }
}
