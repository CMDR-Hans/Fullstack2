/* eslint-disable react-refresh/only-export-components */
import { createContext, useContext, useEffect, useState } from 'react';
import BookService from '../service/BookService';

const AuthContext = createContext(null);
const SESSION_KEY = 'sonido-vivo-session';
const LEGACY_USERS_KEY = 'sonido-vivo-users';

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    try {
      const session = JSON.parse(localStorage.getItem(SESSION_KEY));
      return session?.accessToken ? session : null;
    } catch {
      return null;
    } finally {
      localStorage.removeItem(LEGACY_USERS_KEY);
    }
  });

  useEffect(() => {
    if (user) localStorage.setItem(SESSION_KEY, JSON.stringify(user));
    else localStorage.removeItem(SESSION_KEY);
  }, [user]);

  const saveSession = (authResponse, nombre = authResponse.email) => {
    const sessionUser = {
      username: authResponse.email,
      role: authResponse.role.toLowerCase() === 'admin' ? 'admin' : 'cliente',
      nombre,
      accessToken: authResponse.accessToken,
      clienteId: authResponse.clienteId,
    };
    localStorage.setItem(SESSION_KEY, JSON.stringify(sessionUser));
    setUser(sessionUser);
    return sessionUser;
  };

  const login = async (email, password) => {
    const { data } = await BookService.login({ email: email.trim(), password });
    return saveSession(data);
  };

  const register = async (account) => {
    const { data } = await BookService.register(account);
    const nombre = `${account.cliente.primerNombre} ${account.cliente.primerApellido}`.trim();
    return saveSession(data, nombre);
  };

  const logout = () => setUser(null);

  const value = { user, login, register, logout };
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth debe usarse dentro de AuthProvider');
  return context;
}
