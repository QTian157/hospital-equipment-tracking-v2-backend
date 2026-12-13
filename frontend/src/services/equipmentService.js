import apiClient from '@config/api-client';

// Equipment CRUD & Summary

export const searchEquipment = async (params = {}) => {
    const response = await apiClient.get('/equipment', { params });
    return response.data;
};

export const getEquipmentSummary = async () => {
    const response = await apiClient.get('/equipment/summary');
    return response.data;
};

export const getEquipmentById = async (id) => {
    const response = await apiClient.get(`/equipment/${id}`);
    return response.data;
};

export const createEquipment = async (request) => {
    const response = await apiClient.post('/equipment', request);
    return response.data;
};

export const updateEquipment = async (id, request) => {
    const response = await apiClient.put(`/equipment/${id}`, request);
    return response.data;
};

export const deleteEquipment = async (id) => {
    await apiClient.delete(`/equipment/${id}`);
};


// Equipment Movement

export const moveEquipment = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/movements`, request);
    return response.data;
};

export const getMovementHistory = async (id) => {
    const response = await apiClient.get(`/equipment/${id}/movements`);
    return response.data;
};


// Equipment Assignment

export const assignEquipment = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/assignments`, request);
    return response.data;
};

export const reassignEquipment = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/reassign`, request);
    return response.data;
};

export const unassignEquipment = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/unassign`, request);
    return response.data;
};

export const getAssignmentHistory = async (id) => {
    const response = await apiClient.get(`/equipment/${id}/assignments`);
    return response.data;
};


// Equipment Lifecycle

export const startUse = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/start-use`, request);
    return response.data;
};

export const endUse = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/end-use`, request);
    return response.data;
};

export const reportContamination = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/report-contamination`, request);
    return response.data;
};

export const startCleaning = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/start-cleaning`, request);
    return response.data;
};

export const completeCleaning = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/complete-cleaning`, request);
    return response.data;
};

export const cancelCleaning = async (id, request) => {
    const response = await apiClient.post(`/equipment/${id}/cancel-cleaning`, request);
    return response.data;
};


// Equipment Status History

export const getStatusHistory = async (id) => {
    const response = await apiClient.get(`/equipment/${id}/status-history`);
    return response.data;
};
