import apiClient from '@config/api-client';

// Maintenance Query

export const getAllMaintenance = async () => {
    const response = await apiClient.get('/maintenance');
    return response.data;
};

export const getMaintenanceSummary = async () => {
    const response = await apiClient.get('/maintenance/summary');
    return response.data;
};

export const getMaintenanceById = async (id) => {
    const response = await apiClient.get(`/maintenance/${id}`);
    return response.data;
};

export const getMaintenanceByEquipmentId = async (equipmentId) => {
    const response = await apiClient.get(`/maintenance/equipment/${equipmentId}`);
    return response.data;
};


// Maintenance CRUD

export const createMaintenance = async (request) => {
    const response = await apiClient.post('/maintenance', request);
    return response.data;
};

export const updateMaintenance = async (id, request) => {
    const response = await apiClient.put(`/maintenance/${id}`, request);
    return response.data;
};

export const deleteMaintenance = async (id) => {
    await apiClient.delete(`/maintenance/${id}`);
};


// Maintenance Lifecycle

export const startMaintenance = async (id, request) => {
    const response = await apiClient.post(`/maintenance/${id}/start`, request);
    return response.data;
};

export const completeMaintenance = async (id, request) => {
    const response = await apiClient.post(`/maintenance/${id}/complete`, request);
    return response.data;
};

export const cancelMaintenance = async (id, request) => {
    const response = await apiClient.post(`/maintenance/${id}/cancel`, request);
    return response.data;
};
