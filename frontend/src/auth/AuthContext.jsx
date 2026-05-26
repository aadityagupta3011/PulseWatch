import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { fetchCurrentUser, login, logout, refreshSession, signup } from '../api/authApi';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = sessionStorage.getItem('pulsewatch_access_token');

    async function restoreSession() {
      try {
        if (token) {
          setUser(await fetchCurrentUser());
          return;
        }
        const data = await refreshSession();
        sessionStorage.setItem('pulsewatch_access_token', data.accessToken);
        setUser({ email: data.email, fullName: data.fullName, roles: data.roles });
      } catch {
        sessionStorage.removeItem('pulsewatch_access_token');
        setUser(null);
      } finally {
        setLoading(false);
      }
    }

    restoreSession();
  }, []);

  async function signIn(credentials) {
    const data = await login(credentials);
    sessionStorage.setItem('pulsewatch_access_token', data.accessToken);
    setUser({ email: data.email, fullName: data.fullName, roles: data.roles });
  }

  async function register(payload) {
    const data = await signup(payload);
    sessionStorage.setItem('pulsewatch_access_token', data.accessToken);
    setUser({ email: data.email, fullName: data.fullName, roles: data.roles });
  }

  async function signOut() {
    await logout().catch(() => {});
    sessionStorage.removeItem('pulsewatch_access_token');
    setUser(null);
  }

  const value = useMemo(() => ({
    user,
    loading,
    isAuthenticated: Boolean(user),
    signIn,
    signOut,
    register
  }), [user, loading]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return context;
}
