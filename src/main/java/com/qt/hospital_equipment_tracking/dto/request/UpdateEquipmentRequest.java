package com.qt.hospital_equipment_tracking.dto.request;

import com.qt.hospital_equipment_tracking.model.enums.EquipmentType;
import com.qt.hospital_equipment_tracking.model.enums.EquipmentCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class UpdateEquipmentRequest {

    @NotBlank
    @Size(max = 150)
    private String name;

    @NotBlank
    @Size(max = 100)
    private String assetTag;

    @NotBlank
    @Size(max = 100)
    private String serialNumber;

    @NotNull
    private EquipmentType type;

    @NotNull
    private EquipmentCategory category;

    public UpdateEquipmentRequest() {
    }

    // Generate getters and setters

    public UpdateEquipmentRequest(String name, String assetTag, String serialNumber, EquipmentType type, EquipmentCategory category) {
        this.name = name;
        this.assetTag = assetTag;
        this.serialNumber = serialNumber;
        this.type = type;
        this.category = category;
    }

    public String getName() {
        return name;
    }

    public String getAssetTag() {
        return assetTag;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public EquipmentType getType() {
        return type;
    }

    public EquipmentCategory getCategory() {
        return category;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAssetTag(String assetTag) {
        this.assetTag = assetTag;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public void setType(EquipmentType type) {
        this.type = type;
    }

    public void setCategory(EquipmentCategory category) {
        this.category = category;
    }
}