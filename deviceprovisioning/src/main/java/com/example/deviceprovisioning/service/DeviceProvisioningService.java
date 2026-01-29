package com.example.deviceprovisioning.service;
import java.util.List;

import com.example.deviceprovisioning.model.Device;

public interface DeviceProvisioningService {
    Device provisionDevice(String serialNumber, List<String> selectedFeatureIds);
}
