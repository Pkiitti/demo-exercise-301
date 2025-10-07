package com.iot.backend_server.model;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity // Đánh dấu đây là một bảng trong CSDL
public class Device {

    @Id // Đánh dấu đây là khóa chính
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Tự động tăng ID
    private Long id;

    @Column(unique = true, nullable = false)
    private String deviceId; // ID độc nhất của thiết bị, vd: "esp32-led-01"

    private String name; // Tên gợi nhớ, vd: "Đèn phòng khách"

    private boolean state; // Trạng thái: true = ON, false = OFF
    private Double temperature;
private Double humidity;

    // --- Getters and Setters ---
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isState() {
        return state;
    }

    public void setState(boolean state) {
        this.state = state;
    }
    public Double getTemperature() {
    return temperature;
}

public void setTemperature(Double temperature) {
    this.temperature = temperature;
}

public Double getHumidity() {
    return humidity;
}

public void setHumidity(Double humidity) {
    this.humidity = humidity;
}
}