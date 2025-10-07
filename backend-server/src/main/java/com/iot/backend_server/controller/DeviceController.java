package com.iot.backend_server.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.iot.backend_server.model.Device;
import com.iot.backend_server.repository.DeviceRepository;
import com.iot.backend_server.service.MqttGateway;

@RestController
@CrossOrigin(origins = "*") // Cho phép frontend gọi API từ bất kỳ đâu
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceRepository deviceRepository;
    @Autowired
    private MqttGateway mqttGateway;

    // API để lấy tất cả thiết bị: GET http://localhost:8080/api/devices
    @GetMapping
    public List<Device> getAllDevices() {
        // Gọi hàm mới có sắp xếp thay vì hàm findAll() cũ
        return deviceRepository.findAllByOrderByIdAsc();
    }

    // API để tạo một thiết bị mới: POST http://localhost:8080/api/devices
    @PostMapping
    public Device createDevice(@RequestBody Device device) {
        return deviceRepository.save(device);
    }

    // API để điều khiển (bật/tắt): POST http://localhost:8080/api/devices/{deviceId}/toggle
    @PostMapping("/{deviceId}/toggle")
public ResponseEntity<Device> toggleDeviceState(@PathVariable String deviceId) {
    Optional<Device> deviceOptional = deviceRepository.findByDeviceId(deviceId);

    if (deviceOptional.isPresent()) {
        Device device = deviceOptional.get();
        device.setState(!device.isState()); // Đảo ngược trạng thái
        final Device updatedDevice = deviceRepository.save(device);

        // --- BẮT ĐẦU PHẦN THÊM MỚI ---
        // Tạo topic và nội dung lệnh
        String topic = "devices/" + deviceId + "/command";
        String payload = "{\"state\": \"" + (device.isState() ? "ON" : "OFF") + "\"}";
        
        // Gọi Gateway để gửi lệnh đến MQTT Broker
        mqttGateway.sendToMqtt(payload, topic);
        // --- KẾT THÚC PHẦN THÊM MỚI ---

        return ResponseEntity.ok(updatedDevice);
    } else {
        return ResponseEntity.notFound().build();
    }
}
}