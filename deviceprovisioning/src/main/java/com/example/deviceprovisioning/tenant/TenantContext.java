package com.example.deviceprovisioning.tenant;

/**
 * Thread-local holder for the current tenant (companyId).
 * This ensures each request is scoped to a specific company.
 */
public class TenantContext {

    private static final ThreadLocal<String> CURRENT_TENANT = new ThreadLocal<>();

    private TenantContext() {
        // Utility class - no instantiation
    }

    /**
     * Get the current tenant (companyId) for this thread/request.
     */
    public static String getCurrentTenant() {
        return CURRENT_TENANT.get();
    }

    /**
     * Set the current tenant (companyId) for this thread/request.
     */
    public static void setCurrentTenant(String companyId) {
        CURRENT_TENANT.set(companyId);
    }

    /**
     * Clear the current tenant after request processing.
     * Important to prevent memory leaks in thread pools.
     */
    public static void clear() {
        CURRENT_TENANT.remove();
    }
}



