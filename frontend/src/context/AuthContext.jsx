import { createContext, useContext, useState } from 'react';
import * as authService from '@services/authService';
import {
    getAuthFromStorage,
    saveAuthToStorage,
    removeAuthFromStorage,
} from '@services/storageService';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {

    const [auth, setAuth] = useState(getAuthFromStorage);

    const login = async (credentials) => {
        const response = await authService.login(credentials);

        const authData = {
            token: response.token,
            username: response.username,
            userRole: response.userRole,
        };

        saveAuthToStorage(authData);
        setAuth(authData);
    };

    const register = async (credentials) => {
        return await authService.register(credentials);
    };

    const logout = () => {
        removeAuthFromStorage();
        setAuth(null);
    };

    const isAuthenticated = Boolean(auth?.token);

    return (
        <AuthContext.Provider
            value={{
                auth,
                isAuthenticated,
                login,
                register,
                logout,
            }}
        >
            {children}
        </AuthContext.Provider>
    );
};

export const useAuth = () => {
    return useContext(AuthContext);
};