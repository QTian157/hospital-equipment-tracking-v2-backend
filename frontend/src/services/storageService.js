const AUTH_KEY = 'auth';

export const getAuthFromStorage = () => {
    try {
        return JSON.parse(localStorage.getItem(AUTH_KEY));
    } catch {
        return null;
    }
};

export const saveAuthToStorage = (auth) => {
    localStorage.setItem(AUTH_KEY, JSON.stringify(auth));
};

export const removeAuthFromStorage = () => {
    localStorage.removeItem(AUTH_KEY);
};