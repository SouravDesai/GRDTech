package com.example.deviceprovisioning.store;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

@Component
public class InMemoryCompanyProvisioningStore
        implements CompanyProvisioningStore {

    private final Map<String, String> store = new ConcurrentHashMap<>();

    @Override
    public boolean isCompanyProvisioned(String companyId) {
        return store.containsKey(companyId);
    }

    @Override
    public void saveCompanyPublisher(String companyId, String publisherConnectionId) {
        store.put(companyId, publisherConnectionId);
    }

    @Override
    public String getPublisherConnection(String companyId) {
        return store.get(companyId);
    }
}
