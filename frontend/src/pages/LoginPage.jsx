import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../AuthContext.jsx';
import { authApi } from '../api.js';
import { Building2, Eye, EyeOff } from 'lucide-react';

export default function LoginPage() {
  const [correo, setCorreo] = useState('admin@chn.com.gt');
  const [contrasena, setContrasena] = useState('Admin123!');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [showPassword, setShowPassword] = useState(false);
  const { login } = useAuth();
  const navigate = useNavigate();

  async function handleSubmit(e) {
    e.preventDefault();
    setError('');
    setLoading(true);
    try {
      const response = await authApi.login({ correoElectronico: correo, contrasena });
      login(response);
      navigate('/');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="min-h-screen flex items-center justify-center bg-gradient-to-br from-chn-950 via-chn-900 to-chn-800 relative overflow-hidden">
      <div className="absolute inset-0 opacity-10">
        <div className="absolute top-1/4 left-1/4 w-96 h-96 bg-chn-400 rounded-full blur-3xl" />
        <div className="absolute bottom-1/4 right-1/4 w-80 h-80 bg-chn-300 rounded-full blur-3xl" />
      </div>

      <div className="relative z-10 w-full max-w-md px-6">
        <div className="text-center mb-8">
          <div className="inline-flex items-center justify-center w-16 h-16 bg-white/10 backdrop-blur-sm rounded-2xl mb-4 border border-white/20">
            <Building2 className="w-8 h-8 text-white" />
          </div>
          <h1 className="font-display text-3xl font-bold text-white tracking-tight">
            CHN Prestamos
          </h1>
          <p className="text-chn-200 mt-2 text-sm">
            Sistema de Gestion de Prestamos Bancarios
          </p>
        </div>

        <div className="card p-8">
          <h2 className="font-display text-xl font-semibold text-slate-800 mb-6">Iniciar Sesion</h2>

          {error && (
            <div className="bg-red-50 text-red-700 px-4 py-3 rounded-lg text-sm mb-4 border border-red-200">
              {error}
            </div>
          )}

          <form onSubmit={handleSubmit} className="space-y-4">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1.5">Correo electronico</label>
              <input type="email" value={correo} onChange={e => setCorreo(e.target.value)}
                     className="input-field" placeholder="correo@chn.com.gt" required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1.5">Contrasena</label>
              <div className="relative">
                <input type={showPassword ? 'text' : 'password'} value={contrasena}
                       onChange={e => setContrasena(e.target.value)}
                       className="input-field pr-10" required />
                <button type="button" onClick={() => setShowPassword(!showPassword)}
                        className="absolute right-3 top-1/2 -translate-y-1/2 text-slate-400 hover:text-slate-600">
                  {showPassword ? <EyeOff className="w-4 h-4" /> : <Eye className="w-4 h-4" />}
                </button>
              </div>
            </div>
            <button type="submit" disabled={loading}
                    className="btn-primary w-full flex items-center justify-center gap-2">
              {loading ? (
                <div className="w-5 h-5 border-2 border-white/30 border-t-white rounded-full animate-spin" />
              ) : 'Ingresar'}
            </button>
          </form>

          <p className="text-xs text-slate-400 text-center mt-6">
            Credito Hipotecario Nacional de Guatemala
          </p>
        </div>
      </div>
    </div>
  );
}
