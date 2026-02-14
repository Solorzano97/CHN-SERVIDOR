import { useState, useEffect, useCallback } from 'react';
import { solicitudApi, clienteApi } from '../api.js';
import Modal from '../components/Modal.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { Plus, FileText, CheckCircle, XCircle } from 'lucide-react';

export default function SolicitudesPage() {
  const [solicitudes, setSolicitudes] = useState([]);
  const [clientes, setClientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [modalOpen, setModalOpen] = useState(false);
  const [resolveModal, setResolveModal] = useState(null);
  const [error, setError] = useState('');
  const [saving, setSaving] = useState(false);

  const [form, setForm] = useState({
    clienteId: '', montoSolicitado: '', plazoMeses: '12',
    tasaInteresAnual: '12.00', proposito: ''
  });

  const [resolucion, setResolucion] = useState({ estado: '', motivoResolucion: '' });

  const loadData = useCallback(async () => {
    try {
      setLoading(true);
      const [sol, cli] = await Promise.all([solicitudApi.listar(), clienteApi.listar()]);
      setSolicitudes(sol);
      setClientes(cli);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadData(); }, [loadData]);

  function openCreate() {
    setForm({ clienteId: '', montoSolicitado: '', plazoMeses: '12', tasaInteresAnual: '12.00', proposito: '' });
    setError('');
    setModalOpen(true);
  }

  async function handleCreate(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      await solicitudApi.crear({
        clienteId: parseInt(form.clienteId),
        montoSolicitado: parseFloat(form.montoSolicitado),
        plazoMeses: parseInt(form.plazoMeses),
        tasaInteresAnual: parseFloat(form.tasaInteresAnual),
        proposito: form.proposito
      });
      setModalOpen(false);
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleResolve(estado) {
    if (!resolveModal) return;
    setSaving(true);
    setError('');
    try {
      await solicitudApi.resolver(resolveModal.id, {
        estado,
        motivoResolucion: resolucion.motivoResolucion
      });
      setResolveModal(null);
      await loadData();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  function formatCurrency(amount) {
    return new Intl.NumberFormat('es-GT', { style: 'currency', currency: 'GTQ' }).format(amount);
  }

  function formatDate(dateStr) {
    if (!dateStr) return '-';
    return new Date(dateStr).toLocaleDateString('es-GT', { day: '2-digit', month: 'short', year: 'numeric' });
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl font-bold text-slate-800">Solicitudes de Prestamo</h1>
          <p className="text-sm text-slate-500 mt-1">
            {solicitudes.filter(s => s.estado === 'EN_PROCESO').length} pendientes de resolucion
          </p>
        </div>
        <button onClick={openCreate} className="btn-primary flex items-center gap-2">
          <Plus className="w-4 h-4" /> Nueva Solicitud
        </button>
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="w-8 h-8 border-3 border-chn-200 border-t-chn-600 rounded-full animate-spin" />
        </div>
      ) : solicitudes.length === 0 ? (
        <div className="card p-12 text-center">
          <FileText className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500">No hay solicitudes registradas</p>
        </div>
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-slate-50 border-b border-slate-200">
                  <th className="text-left px-4 py-3 font-medium text-slate-600">Cliente</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600">Monto</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600 hidden md:table-cell">Plazo</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600 hidden md:table-cell">Tasa</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600">Estado</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600 hidden lg:table-cell">Fecha</th>
                  <th className="text-right px-4 py-3 font-medium text-slate-600">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {solicitudes.map(sol => (
                  <tr key={sol.id} className="hover:bg-slate-50/50 transition-colors">
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-800">{sol.clienteNombreCompleto}</div>
                      {sol.proposito && <div className="text-xs text-slate-400 truncate max-w-[200px]">{sol.proposito}</div>}
                    </td>
                    <td className="px-4 py-3 font-medium text-slate-800">{formatCurrency(sol.montoSolicitado)}</td>
                    <td className="px-4 py-3 text-slate-600 hidden md:table-cell">{sol.plazoMeses} meses</td>
                    <td className="px-4 py-3 text-slate-600 hidden md:table-cell">{sol.tasaInteresAnual}%</td>
                    <td className="px-4 py-3"><StatusBadge status={sol.estado} /></td>
                    <td className="px-4 py-3 text-slate-500 text-xs hidden lg:table-cell">{formatDate(sol.fechaSolicitud)}</td>
                    <td className="px-4 py-3 text-right">
                      {sol.estado === 'EN_PROCESO' && (
                        <button onClick={() => { setResolveModal(sol); setResolucion({ estado: '', motivoResolucion: '' }); }}
                                className="text-xs font-medium text-chn-600 hover:text-chn-800 transition-colors">
                          Resolver
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)} title="Nueva Solicitud de Prestamo" wide>
        {error && <div className="bg-red-50 text-red-700 px-4 py-3 rounded-lg text-sm mb-4 border border-red-200">{error}</div>}
        <form onSubmit={handleCreate} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-600 mb-1">Cliente</label>
            <select className="input-field" value={form.clienteId}
                    onChange={e => setForm(p => ({ ...p, clienteId: e.target.value }))} required>
              <option value="">Seleccionar cliente...</option>
              {clientes.map(c => (
                <option key={c.id} value={c.id}>{c.nombre} {c.apellido} - {c.numeroIdentificacion}</option>
              ))}
            </select>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Monto (Q)</label>
              <input type="number" step="0.01" min="1" className="input-field"
                     value={form.montoSolicitado}
                     onChange={e => setForm(p => ({ ...p, montoSolicitado: e.target.value }))} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Plazo (meses)</label>
              <input type="number" min="1" max="360" className="input-field"
                     value={form.plazoMeses}
                     onChange={e => setForm(p => ({ ...p, plazoMeses: e.target.value }))} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Tasa Interes (%)</label>
              <input type="number" step="0.01" min="0" className="input-field"
                     value={form.tasaInteresAnual}
                     onChange={e => setForm(p => ({ ...p, tasaInteresAnual: e.target.value }))} required />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-600 mb-1">Proposito</label>
            <input className="input-field" value={form.proposito}
                   onChange={e => setForm(p => ({ ...p, proposito: e.target.value }))}
                   placeholder="Compra de vivienda, vehiculo, etc." />
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">Cancelar</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving ? 'Creando...' : 'Crear Solicitud'}
            </button>
          </div>
        </form>
      </Modal>

      <Modal open={!!resolveModal} onClose={() => setResolveModal(null)} title="Resolver Solicitud">
        {resolveModal && (
          <div className="space-y-4">
            <div className="bg-slate-50 rounded-lg p-4 space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-slate-500">Cliente:</span>
                <span className="font-medium">{resolveModal.clienteNombreCompleto}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Monto:</span>
                <span className="font-medium">{formatCurrency(resolveModal.montoSolicitado)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Plazo:</span>
                <span className="font-medium">{resolveModal.plazoMeses} meses</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Tasa:</span>
                <span className="font-medium">{resolveModal.tasaInteresAnual}%</span>
              </div>
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Motivo / Observaciones</label>
              <textarea className="input-field h-20 resize-none" value={resolucion.motivoResolucion}
                        onChange={e => setResolucion(p => ({ ...p, motivoResolucion: e.target.value }))}
                        placeholder="Motivo de la resolucion..." />
            </div>
            {error && <div className="bg-red-50 text-red-700 px-4 py-3 rounded-lg text-sm border border-red-200">{error}</div>}
            <div className="flex justify-end gap-3">
              <button onClick={() => handleResolve('RECHAZADO')} className="btn-danger flex items-center gap-2" disabled={saving}>
                <XCircle className="w-4 h-4" /> Rechazar
              </button>
              <button onClick={() => handleResolve('APROBADO')} className="btn-success flex items-center gap-2" disabled={saving}>
                <CheckCircle className="w-4 h-4" /> Aprobar
              </button>
            </div>
          </div>
        )}
      </Modal>
    </div>
  );
}
