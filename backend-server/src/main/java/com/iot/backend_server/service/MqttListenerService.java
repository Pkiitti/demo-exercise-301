package com.iot.backend_server.service;

import java.util.Map;
import java.util.UUID;

import org.eclipse.paho.client.mqttv3.IMqttDeliveryToken;
import org.eclipse.paho.client.mqttv3.MqttCallback;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.eclipse.paho.client.mqttv3.MqttConnectOptions;
import org.eclipse.paho.client.mqttv3.MqttException;
import org.eclipse.paho.client.mqttv3.MqttMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.annotation.PostConstruct;

@Service
public class MqttListenerService implements MqttCallback {

    @Value("${mqtt.broker.url}")
    private String brokerUrl;

    @Value("${mqtt.client.id}_subscriber")
    private String baseClientId;

    @Autowired
    private DeviceUpdateService deviceUpdateService;

    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    public void connect() {
        try {
            String uniqueClientId = baseClientId + "-" + UUID.randomUUID().toString();
            System.out.println(">>> Connecting MQTT Subscriber with unique Client ID: " + uniqueClientId);
            
            MqttClient client = new MqttClient(brokerUrl, uniqueClientId, null);

            MqttConnectOptions options = new MqttConnectOptions();
            options.setAutomaticReconnect(true);
            options.setCleanSession(true);
            client.setCallback(this);
            client.connect(options);
            client.subscribe("devices/+/sensors");
            System.out.println(">>> MQTT Subscriber connected and subscribed to devices/+/sensors");
        } catch (MqttException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void connectionLost(Throwable cause) {
        System.err.println("!!!!!!!!!! MQTT connection lost !!!!!!!!!!");
        cause.printStackTrace();
    }

    @Override
    public void messageArrived(String topic, MqttMessage message) throws Exception {
        String payload = new String(message.getPayload());
        System.out.println("Received sensor data on topic " + topic + ": " + payload);

        try { // Thêm try-catch để an toàn hơn
            String[] topicParts = topic.split("/");
            if (topicParts.length == 3) {
                String deviceId = topicParts[1];
                
                // --- THAY ĐỔI QUAN TRỌNG: ĐỌC SANG KIỂU NUMBER ---
                Map<String, Number> data = mapper.readValue(payload, Map.class);
                
                Number tempNum = data.get("temperature");
                Number humNum = data.get("humidity");

                if (tempNum != null && humNum != null) {
                    // Chuyển đổi an toàn sang kiểu double
                    double temperature = tempNum.doubleValue();
                    double humidity = humNum.doubleValue();
                    // --- KẾT THÚC THAY ĐỔI ---
                    
                    deviceUpdateService.updateSensorData(deviceId, temperature, humidity);
                }
            }
        } catch (Exception e) {
             System.err.println("!!!!!!!!!! ERROR processing MQTT message !!!!!!!!!!");
             e.printStackTrace();
        }
    }

    @Override
    public void deliveryComplete(IMqttDeliveryToken token) {
        // Not used
    }
}