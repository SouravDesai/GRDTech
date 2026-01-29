package com.example.deviceprovisioning.service;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.deviceprovisioning.client.DittoProvisionContext;
import com.example.deviceprovisioning.client.DittoServiceClient;
import com.example.deviceprovisioning.model.Device;
import com.example.deviceprovisioning.repository.DeviceRepository;
import com.example.deviceprovisioning.tenant.TenantContext;

@Service
public class DeviceProvisioningServiceImpl implements DeviceProvisioningService {

    private static final Logger log =
            LoggerFactory.getLogger(DeviceProvisioningServiceImpl.class);

    private final DittoServiceClient dittoServiceClient;
    private final DeviceRepository deviceRepository;

    public DeviceProvisioningServiceImpl(DittoServiceClient dittoServiceClient,
                                         DeviceRepository deviceRepository) {
        this.dittoServiceClient = dittoServiceClient;
        this.deviceRepository = deviceRepository;
    }

    /**
     * Get the current company ID from tenant context.
     */
    private String getCurrentCompanyId() {
        String companyId = TenantContext.getCurrentTenant();
        if (companyId == null || companyId.isBlank()) {
            throw new IllegalStateException("No company context available. Missing X-Company-Id header?");
        }
        return companyId;
    }

    @Override
    public Device provisionDevice(String serialNumber, List<String> selectedFeatureIds) {
        String companyId = getCurrentCompanyId();

        log.info("Starting provisioning for companyId={}, device={}, selectedFeatures={}", 
                 companyId, serialNumber, selectedFeatureIds);

        // Find existing device or throw error
        Device device = deviceRepository.findByCompanyIdAndSerialNumber(companyId, serialNumber)
                .orElseThrow(() -> {
                    log.error("Device not found for companyId={}, serialNumber={}", companyId, serialNumber);
                    return new RuntimeException(
                            "Device not found. Please create the device first using /api/V1/deviceAdd/create");
                });

        // Check if already provisioned
        if (device.isProvisioned()) {
            log.warn("Device already provisioned for companyId={}, serialNumber={}", companyId, serialNumber);
            throw new IllegalStateException("Device is already provisioned");
        }

        // Provision in Ditto
        DittoProvisionContext context =
                dittoServiceClient.provisionDevice(companyId, serialNumber, selectedFeatureIds);

        // Update device with provisioning info
        device.setProvisioned(true);
        device.setThingId(context.getThingId());
        device.setPolicyId(context.getPolicyId());
        device.setConnectionId(context.getConnectionId());

        // 🔹 SAVE to database!
        Device savedDevice = deviceRepository.save(device);

        log.info("Provisioning completed and saved for companyId={}, device={}", companyId, serialNumber);

        return savedDevice;
    }
}
