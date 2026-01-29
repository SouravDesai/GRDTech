package com.example.deviceprovisioning.store;


public interface CompanyProvisioningStore {

    boolean isCompanyProvisioned(String companyId);

    void saveCompanyPublisher(String companyId, String publisherConnectionId);

    String getPublisherConnection(String companyId);
}
