import axios from 'axios';
import { getAuthFromStorage } from '@services/storageService';

const apiClient = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
});

apiClient.interceptors.request.use((config) => {
    const auth = getAuthFromStorage();

    if (auth && auth.token){
        config.headers.Authorization = `Bearer ${auth.token}`;
    }

    return config;
});

export default apiClient;