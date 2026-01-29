package com.example.deviceprovisioning.service;

import java.util.List;

import com.example.deviceprovisioning.model.Device;

/**
 * Device service with multi-tenant support.
 * All operations are scoped to the current company from TenantContext.
 */
public interface DeviceService {

    /**
     * Create a device for the current company.
     */
    Device createDevice(Device device);

    /**
     * Get device by serial number for the current company only.
     */
    Device getDeviceBySerialNumber(String serialNumber);

    /**
     * Get all devices for the current company only.
     */
    List<Device> getAllDevices();

    /**
     * Update device for the current company.
     */
    Device updateDevice(String serialNumber, Device device);

    /**
     * Delete device for the current company.
     */
    void deleteDevice(String serialNumber);

    /**
     * Get count of devices for the current company.
     */
    long getDeviceCount();
}
