package com.example.deviceprovisioning.controller;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.example.deviceprovisioning.model.Device;
import com.example.deviceprovisioning.service.DeviceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/V1/deviceAdd")
public class DeviceController {

    private static final Logger log =
            LoggerFactory.getLogger(DeviceController.class);

    @Autowired
    private DeviceService deviceProvisioningService;

    // CREATE DEVICE
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public Device createDevice(@Valid @RequestBody Device device) {

        log.info("Received request to create device with serialNumber={}",
                device.getSerialNumber());

        Device savedDevice = deviceProvisioningService.createDevice(device);

        log.info("Device created successfully with serialNumber={}",
                savedDevice.getSerialNumber());

        return savedDevice;
    }

    // GET DEVICE BY SERIAL NUMBER
    @GetMapping("/get/{serialNumber}")
    public Device getDevice(@PathVariable String serialNumber) {

        log.info("Received request to fetch device with serialNumber={}", serialNumber);

        return deviceProvisioningService.getDeviceBySerialNumber(serialNumber);
    }

    // GET ALL DEVICES
    @GetMapping("/getall")
    public List<Device> getAllDevices() {

        log.info("Received request to fetch all devices");

        return deviceProvisioningService.getAllDevices();
    }

    // UPDATE DEVICE
    @PutMapping("/update/{serialNumber}")
    public Device updateDevice(
            @PathVariable String serialNumber,
            @Valid @RequestBody Device device) {

        log.info("Received request to update device with serialNumber={}", serialNumber);

        Device updatedDevice =
                deviceProvisioningService.updateDevice(serialNumber, device);

        log.info("Device updated successfully with serialNumber={}",
                updatedDevice.getSerialNumber());

        return updatedDevice;
    }

    // DELETE DEVICE
    @DeleteMapping("/delete/{serialNumber}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteDevice(@PathVariable String serialNumber) {

        log.info("Received request to delete device with serialNumber={}", serialNumber);

        deviceProvisioningService.deleteDevice(serialNumber);

        log.info("Device deleted successfully with serialNumber={}", serialNumber);
    }
}
