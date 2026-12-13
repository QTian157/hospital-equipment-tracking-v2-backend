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

    const isAuthenticated = auth !== null && Boolean(auth.token);

    const isAdmin = isAuthenticated && auth.userRole === 'ADMIN';
    const isStaff = isAuthenticated && auth.userRole === 'STAFF';
    const isGuest = isAuthenticated && auth.userRole === 'GUEST';

    const canEdit = isAdmin || isStaff;
    const canDelete = isAdmin;

    return (
        <AuthContext.Provider
            value={{
                auth,
                isAuthenticated,
                isAdmin,
                isStaff,
                isGuest,
                canEdit,
                canDelete,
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