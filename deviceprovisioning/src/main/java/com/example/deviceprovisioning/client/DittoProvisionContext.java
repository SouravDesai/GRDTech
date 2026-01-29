package com.example.deviceprovisioning.client;

public class DittoProvisionContext {

    private String policyId;
    private String thingId;
    private String connectionId;

    public DittoProvisionContext(String policyId1, String thingId1, String publisherConnectionId, String subscriberConnectionId) {
    }

    public DittoProvisionContext(String policyId, String thingId, String connectionId) {
        this.policyId = policyId;
        this.thingId = thingId;
        this.connectionId = connectionId;
    }

    public String getPolicyId() {
        return policyId;
    }

    public void setPolicyId(String policyId) {
        this.policyId = policyId;
    }

    public String getThingId() {
        return thingId;
    }

    public void setThingId(String thingId) {
        this.thingId = thingId;
    }

    public String getConnectionId() {
        return connectionId;
    }

    public void setConnectionId(String connectionId) {
        this.connectionId = connectionId;
    }
}
