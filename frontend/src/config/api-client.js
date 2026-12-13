import axios from 'axios';
import {
    getAuthFromStorage,
    removeAuthFromStorage,
} from '@services/storageService';

const apiClient = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL,
});

// Request Interceptor
apiClient.interceptors.request.use(
    (config) => {
        const isLoginRequest = config.url === '/auth/login';
        const isRegisterRequest = config.url === '/auth/register';

        if (!isLoginRequest && !isRegisterRequest) {
            const auth = getAuthFromStorage();

            if (auth && auth.token) {
                config.headers.Authorization = `Bearer ${auth.token}`;
            }
        }

        return config;
    },
    (error) => {
        return Promise.reject(error);
    }
);

// Response Interceptor
apiClient.interceptors.response.use(
    (response) => {
        return response;
    },
    (error) => {
        const auth = getAuthFromStorage();

        const isUnauthorized =
            error.response && error.response.status === 401;

        if (isUnauthorized && auth) {
            removeAuthFromStorage();
            window.location.href = '/login';
        }

        return Promise.reject(error);
    }
);

export default apiClient;