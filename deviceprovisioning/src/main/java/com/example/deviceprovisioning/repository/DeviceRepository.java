package com.example.deviceprovisioning.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import com.example.deviceprovisioning.model.Device;

@Repository
public interface DeviceRepository extends MongoRepository<Device, String> {

    // 🔹 Multi-tenant queries - All queries MUST include companyId

    /**
     * Find device by serial number within a specific company.
     * Company 1 cannot see devices of Company 2.
     */
    Optional<Device> findByCompanyIdAndSerialNumber(String companyId, String serialNumber);

    /**
     * Get all devices for a specific company only.
     */
    List<Device> findAllByCompanyId(String companyId);

    /**
     * Check if device exists within a specific company.
     */
    boolean existsByCompanyIdAndSerialNumber(String companyId, String serialNumber);

    /**
     * Delete device by serial number within a specific company.
     */
    void deleteByCompanyIdAndSerialNumber(String companyId, String serialNumber);

    /**
     * Count devices for a specific company.
     */
    long countByCompanyId(String companyId);
}
