// src/main/java/com/iot/backend_server/repository/DeviceRepository.java
package com.iot.backend_server.repository;

import java.util.List; // << NHỚ THÊM IMPORT NÀY
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.iot.backend_server.model.Device;

public interface DeviceRepository extends JpaRepository<Device, Long> {
    Optional<Device> findByDeviceId(String deviceId);

    // --- THAY THẾ CHO findAll() ---
    // Tự động tìm tất cả và sắp xếp theo trường 'id' tăng dần
    List<Device> findAllByOrderByIdAsc();
    // --- KẾT THÚC ---
}