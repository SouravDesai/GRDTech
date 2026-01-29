package com.example.deviceprovisioning.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.deviceprovisioning.model.Device;
import com.example.deviceprovisioning.repository.DeviceRepository;
import com.example.deviceprovisioning.tenant.TenantContext;

/**
 * Multi-tenant device service implementation.
 * All operations are automatically scoped to the current company from TenantContext.
 * Company 1 cannot see or modify devices of Company 2.
 */
@Service
public class DeviceServiceImpl implements DeviceService {

    private static final Logger log =
            LoggerFactory.getLogger(DeviceServiceImpl.class);

    @Autowired
    private DeviceRepository deviceRepository;

    /**
     * Get the current company ID from tenant context.
     * Throws exception if no tenant is set.
     */
    private String getCurrentCompanyId() {
        String companyId = TenantContext.getCurrentTenant();
        if (companyId == null || companyId.isBlank()) {
            throw new IllegalStateException("No company context available. Missing X-Company-Id header?");
        }
        return companyId;
    }

    @Override
    public Device createDevice(Device device) {
        String companyId = getCurrentCompanyId();

        log.debug("Creating device for companyId={}, serialNumber={}",
                companyId, device.getSerialNumber());

        // Check if device already exists for THIS company
        if (deviceRepository.existsByCompanyIdAndSerialNumber(companyId, device.getSerialNumber())) {
            log.warn("Device already exists for companyId={}, serialNumber={}",
                    companyId, device.getSerialNumber());
            throw new IllegalStateException("Device already exists for this company");
        }

        // Set the company ID on the device
        device.setCompanyId(companyId);

        Device savedDevice = deviceRepository.save(device);

        log.info("Device saved for companyId={}, serialNumber={}",
                companyId, savedDevice.getSerialNumber());

        return savedDevice;
    }

    @Override
    public Device getDeviceBySerialNumber(String serialNumber) {
        String companyId = getCurrentCompanyId();

        log.debug("Fetching device for companyId={}, serialNumber={}", companyId, serialNumber);

        // Only fetch device if it belongs to THIS company
        return deviceRepository.findByCompanyIdAndSerialNumber(companyId, serialNumber)
                .orElseThrow(() -> {
                    log.error("Device not found for companyId={}, serialNumber={}",
                            companyId, serialNumber);
                    return new RuntimeException(
                            "Device not found with serial number: " + serialNumber);
                });
    }

    @Override
    public List<Device> getAllDevices() {
        String companyId = getCurrentCompanyId();

        log.debug("Fetching all devices for companyId={}", companyId);

        // Only fetch devices for THIS company
        List<Device> devices = deviceRepository.findAllByCompanyId(companyId);

        log.info("Total devices found for companyId={}: {}", companyId, devices.size());

        return devices;
    }

    @Override
    public Device updateDevice(String serialNumber, Device device) {
        String companyId = getCurrentCompanyId();

        log.info("Updating device for companyId={}, serialNumber={}", companyId, serialNumber);

        // Get existing device (will throw if not found OR not owned by this company)
        Device existingDevice = getDeviceBySerialNumber(serialNumber);

        existingDevice.setDeviceName(device.getDeviceName());
        existingDevice.setDeviceType(device.getDeviceType());
        existingDevice.setManufacturer(device.getManufacturer());
        existingDevice.setFirmwareVersion(device.getFirmwareVersion());
        // Note: We do NOT allow changing serialNumber or companyId

        Device updatedDevice = deviceRepository.save(existingDevice);

        log.info("Device updated successfully for companyId={}, serialNumber={}",
                companyId, updatedDevice.getSerialNumber());

        return updatedDevice;
    }

    @Override
    public void deleteDevice(String serialNumber) {
        String companyId = getCurrentCompanyId();

        log.info("Deleting device for companyId={}, serialNumber={}", companyId, serialNumber);

        // Verify device exists and belongs to this company before deleting
        if (!deviceRepository.existsByCompanyIdAndSerialNumber(companyId, serialNumber)) {
            throw new RuntimeException("Device not found with serial number: " + serialNumber);
        }

        deviceRepository.deleteByCompanyIdAndSerialNumber(companyId, serialNumber);

        log.info("Device deleted for companyId={}, serialNumber={}", companyId, serialNumber);
    }

    @Override
    public long getDeviceCount() {
        String companyId = getCurrentCompanyId();
        return deviceRepository.countByCompanyId(companyId);
    }
}
