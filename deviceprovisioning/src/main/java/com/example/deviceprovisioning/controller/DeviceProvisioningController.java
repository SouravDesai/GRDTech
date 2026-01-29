package com.example.deviceprovisioning.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.deviceprovisioning.DTO.ProvisioningRequestDTO;
import com.example.deviceprovisioning.model.Device;
import com.example.deviceprovisioning.service.DeviceProvisioningService;

@RestController
@RequestMapping("/api/V1/deviceProvisioning")
public class DeviceProvisioningController {

    private static final Logger log =
            LoggerFactory.getLogger(DeviceProvisioningController.class);

    @Autowired
    private DeviceProvisioningService provisioningService;

    @PostMapping("/provision/{serialNumber}")
    public Device provisionDevice(@PathVariable String serialNumber, 
                                  @RequestBody(required = false) ProvisioningRequestDTO request) {

        List<String> features = null;
        if (request != null && request.getSelectedFeatureIds() != null) {
            features = request.getSelectedFeatureIds();
        }

        log.info("🚀 Provisioning started for device={} with features={}", serialNumber, features);

        Device device = provisioningService.provisionDevice(serialNumber, features);

        log.info("✅ Provisioning completed for device={}", serialNumber);

        return device;
    }
}
