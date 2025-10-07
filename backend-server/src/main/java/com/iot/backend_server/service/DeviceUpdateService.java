// src/main/java/com/iot/backend_server/service/DeviceUpdateService.java
package com.iot.backend_server.service;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.iot.backend_server.model.Device;
import com.iot.backend_server.repository.DeviceRepository;

@Service
public class DeviceUpdateService {

    @Autowired
    private DeviceRepository deviceRepository;

    @Transactional
    public void updateSensorData(String deviceId, double temperature, double humidity) {
        try { // --- BẮT ĐẦU KHỐI TRY-CATCH ĐỂ BẮT LỖI ---
            Optional<Device> deviceOptional = deviceRepository.findByDeviceId(deviceId);

            if (deviceOptional.isPresent()) {
                Device device = deviceOptional.get();
                device.setTemperature(temperature);
                device.setHumidity(humidity);
                deviceRepository.save(device);
                System.out.println(">>> Transactionally updated and committed sensor data for device: " + deviceId);
            } else {
                System.out.println(">>> Device with ID " + deviceId + " not found. Cannot update sensor data.");
            }
        } catch (Exception e) {
            // --- NẾU CÓ LỖI KHI LƯU, NÓ SẼ IN RA ĐÂY ---
            System.err.println("!!!!!!!!!! FAILED TO SAVE SENSOR DATA TO DATABASE !!!!!!!!!!");
            e.printStackTrace();
        }
    }
}