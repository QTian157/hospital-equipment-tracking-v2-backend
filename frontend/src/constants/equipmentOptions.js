// Equipment Type
export const equipmentTypeOptions = [
    { value: "ANESTHESIA_MACHINE", label: "Anesthesia Machine" },
    { value: "AUTOCLAVE", label: "Autoclave" },
    { value: "C_ARM", label: "C-Arm" },
    { value: "CASE_CART", label: "Case Cart" },
    { value: "INFUSION_PUMP", label: "Infusion Pump" },
    { value: "PATIENT_MONITOR", label: "Patient Monitor" },
    { value: "STRETCHER", label: "Stretcher" },
    { value: "ULTRASOUND", label: "Ultrasound" },
    { value: "WASHER_DISINFECTOR", label: "Washer Disinfector" },
    { value: "WHEELCHAIR", label: "Wheelchair" }
];

// Equipment Category
export const equipmentCategoryOptions = [
    { value: "IMAGING", label: "Imaging" },
    { value: "LIFE_SUPPORT", label: "Life Support" },
    { value: "LOGISTICS", label: "Logistics" },
    { value: "PROCEDURE", label: "Procedure" },
    { value: "STERILE_PROCESSING", label: "Sterile Processing" }
];

// Mobility
export const mobilityOptions = [
    { value: true, label: "Mobile" },
    { value: false, label: "Fixed" }
];

// Availability
export const availabilityOptions = [
    { value: "AVAILABLE", label: "Available" },
    { value: "IN_USE", label: "In Use" },
    { value: "UNAVAILABLE", label: "Unavailable" }
];

// Usage Status
export const usageStatusOptions = [
    { value: "IDLE", label: "Idle" },
    { value: "IN_USE", label: "In Use" }
];

// Cleaning Status
export const cleaningStatusOptions = [
    { value: "NOT_REQUIRED", label: "Not Required" },
    { value: "CLEAN", label: "Clean" },
    { value: "DIRTY", label: "Dirty" },
    { value: "IN_CLEANING", label: "In Cleaning" }
];

// Repair Status
export const repairStatusOptions = [
    { value: "ACTIVE", label: "Active" },
    { value: "IN_REPAIR", label: "In Repair" }
];