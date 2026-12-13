import apiClient from '@config/api-client';

export const getDepartments = async () => {
    const response = await apiClient.get('/departments');
    return response.data;
};

export const getRooms = async (params = {}) => {
    const response = await apiClient.get('/rooms', {
        params,
    });
    return response.data;
};

export const getPeople = async (params = {}) => {
    const response = await apiClient.get('/people', {
        params,
    });
    return response.data;
};