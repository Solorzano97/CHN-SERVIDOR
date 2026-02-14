import { createContext, useContext, useState, useCallback } from 'react';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('chn_user');
    return stored ? JSON.parse(stored) : null;
  });

  const login = useCallback((authResponse) => {
    localStorage.setItem('chn_token', authResponse.token);
    localStorage.setItem('chn_user', JSON.stringify({
      id: authResponse.usuarioId,
      nombre: authResponse.nombreCompleto,
      rol: authResponse.rol,
    }));
    setUser({ id: authResponse.usuarioId, nombre: authResponse.nombreCompleto, rol: authResponse.rol });
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('chn_token');
    localStorage.removeItem('chn_user');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, login, logout, isAuthenticated: !!user }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used within AuthProvider');
  return context;
}
