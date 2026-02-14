import { useState, useEffect, useCallback } from 'react';
import { prestamoApi } from '../api.js';
import Modal from '../components/Modal.jsx';
import StatusBadge from '../components/StatusBadge.jsx';
import { Wallet, DollarSign, ChevronDown, ChevronUp, Receipt } from 'lucide-react';

export default function PrestamosPage() {
  const [prestamos, setPrestamos] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [payModal, setPayModal] = useState(null);
  const [payForm, setPayForm] = useState({ montoPago: '', observaciones: '' });
  const [saving, setSaving] = useState(false);
  const [expanded, setExpanded] = useState(null);

  const loadPrestamos = useCallback(async () => {
    try {
      setLoading(true);
      setPrestamos(await prestamoApi.listar());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadPrestamos(); }, [loadPrestamos]);

  async function handlePayment(e) {
    e.preventDefault();
    if (!payModal) return;
    setSaving(true);
    setError('');
    try {
      await prestamoApi.registrarPago({
        prestamoId: payModal.id,
        montoPago: parseFloat(payForm.montoPago),
        observaciones: payForm.observaciones
      });
      setPayModal(null);
      await loadPrestamos();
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

  function progressPercent(prestamo) {
    if (prestamo.montoAprobado === 0) return 0;
    return Math.min(100, (prestamo.totalPagado / prestamo.montoAprobado) * 100);
  }

  return (
    <div className="space-y-6">
      <div>
        <h1 className="font-display text-2xl font-bold text-slate-800">Prestamos Aprobados</h1>
        <p className="text-sm text-slate-500 mt-1">
          {prestamos.filter(p => p.estado === 'ACTIVO').length} prestamos activos
        </p>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
        <div className="card p-5">
          <p className="text-sm text-slate-500">Total Desembolsado</p>
          <p className="font-display text-2xl font-bold text-slate-800 mt-1">
            {formatCurrency(prestamos.reduce((sum, p) => sum + p.montoAprobado, 0))}
          </p>
        </div>
        <div className="card p-5">
          <p className="text-sm text-slate-500">Total Cobrado</p>
          <p className="font-display text-2xl font-bold text-emerald-600 mt-1">
            {formatCurrency(prestamos.reduce((sum, p) => sum + p.totalPagado, 0))}
          </p>
        </div>
        <div className="card p-5">
          <p className="text-sm text-slate-500">Saldo Pendiente Total</p>
          <p className="font-display text-2xl font-bold text-amber-600 mt-1">
            {formatCurrency(prestamos.reduce((sum, p) => sum + p.saldoPendiente, 0))}
          </p>
        </div>
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="w-8 h-8 border-3 border-chn-200 border-t-chn-600 rounded-full animate-spin" />
        </div>
      ) : prestamos.length === 0 ? (
        <div className="card p-12 text-center">
          <Wallet className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500">No hay prestamos aprobados</p>
        </div>
      ) : (
        <div className="space-y-3">
          {prestamos.map(prestamo => (
            <div key={prestamo.id} className="card overflow-hidden">
              <div className="p-5">
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                  <div>
                    <div className="flex items-center gap-3">
                      <h3 className="font-medium text-slate-800">{prestamo.clienteNombreCompleto}</h3>
                      <StatusBadge status={prestamo.estado} />
                    </div>
                    <p className="text-xs text-slate-400 mt-1">
                      Aprobado: {formatDate(prestamo.fechaAprobacion)} | Vence: {formatDate(prestamo.fechaVencimiento)}
                    </p>
                  </div>
                  <div className="flex items-center gap-2">
                    {prestamo.estado === 'ACTIVO' && (
                      <button onClick={() => { setPayModal(prestamo); setPayForm({ montoPago: '', observaciones: '' }); setError(''); }}
                              className="btn-primary text-sm flex items-center gap-1.5">
                        <DollarSign className="w-4 h-4" /> Registrar Pago
                      </button>
                    )}
                    <button onClick={() => setExpanded(expanded === prestamo.id ? null : prestamo.id)}
                            className="p-2 text-slate-400 hover:text-slate-600 rounded-lg hover:bg-slate-50 transition-all">
                      {expanded === prestamo.id ? <ChevronUp className="w-5 h-5" /> : <ChevronDown className="w-5 h-5" />}
                    </button>
                  </div>
                </div>

                <div className="grid grid-cols-2 sm:grid-cols-4 gap-4 mt-4">
                  <div>
                    <p className="text-xs text-slate-400">Monto Aprobado</p>
                    <p className="font-medium text-slate-800">{formatCurrency(prestamo.montoAprobado)}</p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-400">Cuota Mensual</p>
                    <p className="font-medium text-slate-800">{formatCurrency(prestamo.cuotaMensual)}</p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-400">Total Pagado</p>
                    <p className="font-medium text-emerald-600">{formatCurrency(prestamo.totalPagado)}</p>
                  </div>
                  <div>
                    <p className="text-xs text-slate-400">Saldo Pendiente</p>
                    <p className="font-medium text-amber-600">{formatCurrency(prestamo.saldoPendiente)}</p>
                  </div>
                </div>

                <div className="mt-4">
                  <div className="flex items-center justify-between text-xs text-slate-500 mb-1">
                    <span>Progreso de pago</span>
                    <span>{progressPercent(prestamo).toFixed(1)}%</span>
                  </div>
                  <div className="w-full bg-slate-100 rounded-full h-2">
                    <div className="bg-gradient-to-r from-chn-500 to-emerald-500 h-2 rounded-full transition-all duration-500"
                         style={{ width: `${progressPercent(prestamo)}%` }} />
                  </div>
                </div>
              </div>

              {expanded === prestamo.id && (
                <div className="border-t border-slate-100 bg-slate-50/50 p-5">
                  <div className="flex items-center gap-2 mb-3">
                    <Receipt className="w-4 h-4 text-slate-400" />
                    <h4 className="font-medium text-sm text-slate-700">Historial de Pagos</h4>
                  </div>
                  {(!prestamo.pagos || prestamo.pagos.length === 0) ? (
                    <p className="text-sm text-slate-400">Sin pagos registrados</p>
                  ) : (
                    <div className="space-y-2">
                      {prestamo.pagos.map(pago => (
                        <div key={pago.id} className="flex items-center justify-between bg-white rounded-lg px-4 py-3 border border-slate-100">
                          <div>
                            <p className="text-sm font-medium text-slate-700">{formatCurrency(pago.montoPago)}</p>
                            <p className="text-xs text-slate-400">{formatDate(pago.fechaPago)} | {pago.numeroRecibo}</p>
                          </div>
                          {pago.observaciones && <p className="text-xs text-slate-400 max-w-[200px] truncate">{pago.observaciones}</p>}
                        </div>
                      ))}
                    </div>
                  )}

                  <div className="mt-4 bg-white rounded-lg p-4 border border-slate-100">
                    <h5 className="text-xs font-medium text-slate-500 mb-2">Detalles del Prestamo</h5>
                    <div className="grid grid-cols-2 sm:grid-cols-3 gap-3 text-sm">
                      <div>
                        <span className="text-slate-400">Tasa anual:</span>
                        <span className="ml-1 font-medium">{prestamo.tasaInteresAnual}%</span>
                      </div>
                      <div>
                        <span className="text-slate-400">Plazo:</span>
                        <span className="ml-1 font-medium">{prestamo.plazoMeses} meses</span>
                      </div>
                      <div>
                        <span className="text-slate-400">Solicitud ID:</span>
                        <span className="ml-1 font-medium">#{prestamo.solicitudId}</span>
                      </div>
                    </div>
                  </div>
                </div>
              )}
            </div>
          ))}
        </div>
      )}

      <Modal open={!!payModal} onClose={() => setPayModal(null)} title="Registrar Pago en Efectivo">
        {payModal && (
          <form onSubmit={handlePayment} className="space-y-4">
            <div className="bg-slate-50 rounded-lg p-4 space-y-2 text-sm">
              <div className="flex justify-between">
                <span className="text-slate-500">Cliente:</span>
                <span className="font-medium">{payModal.clienteNombreCompleto}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Saldo Pendiente:</span>
                <span className="font-medium text-amber-600">{formatCurrency(payModal.saldoPendiente)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-slate-500">Cuota Mensual:</span>
                <span className="font-medium">{formatCurrency(payModal.cuotaMensual)}</span>
              </div>
            </div>

            {error && <div className="bg-red-50 text-red-700 px-4 py-3 rounded-lg text-sm border border-red-200">{error}</div>}

            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Monto del Pago (Q)</label>
              <input type="number" step="0.01" min="0.01" max={payModal.saldoPendiente}
                     className="input-field" value={payForm.montoPago}
                     onChange={e => setPayForm(p => ({ ...p, montoPago: e.target.value }))}
                     placeholder="0.00" required />
              <div className="flex gap-2 mt-2">
                <button type="button"
                        onClick={() => setPayForm(p => ({ ...p, montoPago: payModal.cuotaMensual.toString() }))}
                        className="text-xs text-chn-600 hover:text-chn-800 underline">
                  Cuota mensual ({formatCurrency(payModal.cuotaMensual)})
                </button>
                <button type="button"
                        onClick={() => setPayForm(p => ({ ...p, montoPago: payModal.saldoPendiente.toString() }))}
                        className="text-xs text-chn-600 hover:text-chn-800 underline">
                  Pago total ({formatCurrency(payModal.saldoPendiente)})
                </button>
              </div>
            </div>

            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Observaciones</label>
              <input className="input-field" value={payForm.observaciones}
                     onChange={e => setPayForm(p => ({ ...p, observaciones: e.target.value }))}
                     placeholder="Opcional" />
            </div>

            <div className="flex justify-end gap-3 pt-2">
              <button type="button" onClick={() => setPayModal(null)} className="btn-secondary">Cancelar</button>
              <button type="submit" className="btn-primary" disabled={saving}>
                {saving ? 'Registrando...' : 'Registrar Pago'}
              </button>
            </div>
          </form>
        )}
      </Modal>
    </div>
  );
}
