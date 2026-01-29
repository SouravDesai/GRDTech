package com.example.deviceprovisioning.DTO;

import java.util.List;

public class ProvisioningRequestDTO {

    private String serialNumber;
    private List<String> selectedFeatureIds;

    public ProvisioningRequestDTO() {
    }

    public ProvisioningRequestDTO(String serialNumber, List<String> selectedFeatureIds) {
        this.serialNumber = serialNumber;
        this.selectedFeatureIds = selectedFeatureIds;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public List<String> getSelectedFeatureIds() {
        return selectedFeatureIds;
    }

    public void setSelectedFeatureIds(List<String> selectedFeatureIds) {
        this.selectedFeatureIds = selectedFeatureIds;
    }
}
