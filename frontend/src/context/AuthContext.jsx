import { createContext, useContext, useState, useEffect, useCallback } from 'react';
import api, { unwrap, getErrorMessage } from '../api/api';

const AuthContext = createContext(null);

const STORAGE_KEYS = {
  accessToken: 'accessToken',
  refreshToken: 'refreshToken',
  user: 'user',
};

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem(STORAGE_KEYS.user);
    return stored ? JSON.parse(stored) : null;
  });
  const [loading, setLoading] = useState(true);

  const persistAuth = useCallback((authData) => {
    localStorage.setItem(STORAGE_KEYS.accessToken, authData.accessToken);
    localStorage.setItem(STORAGE_KEYS.refreshToken, authData.refreshToken);
    const userData = {
      userId: authData.userId,
      username: authData.username,
      email: authData.email,
      role: authData.role,
      businessId: authData.businessId,
    };
    localStorage.setItem(STORAGE_KEYS.user, JSON.stringify(userData));
    setUser(userData);
    return userData;
  }, []);

  const clearAuth = useCallback(() => {
    localStorage.removeItem(STORAGE_KEYS.accessToken);
    localStorage.removeItem(STORAGE_KEYS.refreshToken);
    localStorage.removeItem(STORAGE_KEYS.user);
    setUser(null);
  }, []);

  const fetchCurrentUser = useCallback(async () => {
    const token = localStorage.getItem(STORAGE_KEYS.accessToken);
    if (!token) {
      setLoading(false);
      return null;
    }
    try {
      const response = await api.get('/api/auth/me');
      const userData = unwrap(response);
      const mapped = {
        userId: userData.id,
        username: userData.username,
        email: userData.email,
        role: userData.role,
        businessId: userData.businessId,
        firstName: userData.firstName,
        lastName: userData.lastName,
      };
      localStorage.setItem(STORAGE_KEYS.user, JSON.stringify(mapped));
      setUser(mapped);
      return mapped;
    } catch {
      clearAuth();
      return null;
    } finally {
      setLoading(false);
    }
  }, [clearAuth]);

  useEffect(() => {
    fetchCurrentUser();
  }, [fetchCurrentUser]);

  const login = async (username, password) => {
    const response = await api.post('/api/auth/login', {
      usernameOrEmail: username,
      password,
    });
    const authData = unwrap(response);
    return persistAuth(authData);
  };

  const register = async (formData) => {
    const response = await api.post('/api/auth/register', formData);
    const authData = unwrap(response);
    return persistAuth(authData);
  };

  const logout = () => {
    clearAuth();
  };

  const isAuthenticated = !!user && !!localStorage.getItem(STORAGE_KEYS.accessToken);
  const isSuperAdmin = user?.role === 'SUPER_ADMIN';

  const value = {
    user,
    loading,
    isAuthenticated,
    isSuperAdmin,
    login,
    register,
    logout,
    getErrorMessage,
  };

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
