import { useState, useEffect, useCallback } from 'react';
import { clienteApi } from '../api.js';
import Modal from '../components/Modal.jsx';
import ConfirmDialog from '../components/ConfirmDialog.jsx';
import { Plus, Pencil, Trash2, Search, Users } from 'lucide-react';

const emptyForm = {
  nombre: '', apellido: '', numeroIdentificacion: '',
  fechaNacimiento: '', direccion: '', correoElectronico: '', telefono: ''
};

export default function ClientesPage() {
  const [clientes, setClientes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [modalOpen, setModalOpen] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState(emptyForm);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [deleteTarget, setDeleteTarget] = useState(null);
  const [deleting, setDeleting] = useState(false);

  const loadClientes = useCallback(async () => {
    try {
      setLoading(true);
      setClientes(await clienteApi.listar());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadClientes(); }, [loadClientes]);

  function openCreate() {
    setEditing(null);
    setForm(emptyForm);
    setError('');
    setModalOpen(true);
  }

  function openEdit(cliente) {
    setEditing(cliente);
    setForm({
      nombre: cliente.nombre,
      apellido: cliente.apellido,
      numeroIdentificacion: cliente.numeroIdentificacion,
      fechaNacimiento: cliente.fechaNacimiento,
      direccion: cliente.direccion,
      correoElectronico: cliente.correoElectronico,
      telefono: cliente.telefono,
    });
    setError('');
    setModalOpen(true);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    setSaving(true);
    setError('');
    try {
      if (editing) {
        await clienteApi.actualizar(editing.id, form);
      } else {
        await clienteApi.crear(form);
      }
      setModalOpen(false);
      await loadClientes();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete() {
    if (!deleteTarget) return;
    setDeleting(true);
    try {
      await clienteApi.eliminar(deleteTarget.id);
      setDeleteTarget(null);
      await loadClientes();
    } catch (err) {
      setError(err.message);
    } finally {
      setDeleting(false);
    }
  }

  const filteredClientes = clientes.filter(c => {
    const term = search.toLowerCase();
    return c.nombre.toLowerCase().includes(term) ||
           c.apellido.toLowerCase().includes(term) ||
           c.numeroIdentificacion.toLowerCase().includes(term) ||
           c.correoElectronico.toLowerCase().includes(term);
  });

  function updateForm(field, value) {
    setForm(prev => ({ ...prev, [field]: value }));
  }

  return (
    <div className="space-y-6">
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div>
          <h1 className="font-display text-2xl font-bold text-slate-800">Clientes</h1>
          <p className="text-sm text-slate-500 mt-1">{clientes.length} clientes registrados</p>
        </div>
        <button onClick={openCreate} className="btn-primary flex items-center gap-2">
          <Plus className="w-4 h-4" /> Nuevo Cliente
        </button>
      </div>

      <div className="relative">
        <Search className="absolute left-3 top-1/2 -translate-y-1/2 w-4 h-4 text-slate-400" />
        <input type="text" placeholder="Buscar por nombre, identificacion o correo..."
               value={search} onChange={e => setSearch(e.target.value)}
               className="input-field pl-10" />
      </div>

      {loading ? (
        <div className="flex items-center justify-center py-20">
          <div className="w-8 h-8 border-3 border-chn-200 border-t-chn-600 rounded-full animate-spin" />
        </div>
      ) : filteredClientes.length === 0 ? (
        <div className="card p-12 text-center">
          <Users className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <p className="text-slate-500">No se encontraron clientes</p>
        </div>
      ) : (
        <div className="card overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-sm">
              <thead>
                <tr className="bg-slate-50 border-b border-slate-200">
                  <th className="text-left px-4 py-3 font-medium text-slate-600">Nombre</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600">Identificacion</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600 hidden md:table-cell">Correo</th>
                  <th className="text-left px-4 py-3 font-medium text-slate-600 hidden lg:table-cell">Telefono</th>
                  <th className="text-right px-4 py-3 font-medium text-slate-600">Acciones</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredClientes.map(cliente => (
                  <tr key={cliente.id} className="hover:bg-slate-50/50 transition-colors">
                    <td className="px-4 py-3">
                      <div className="font-medium text-slate-800">{cliente.nombre} {cliente.apellido}</div>
                      <div className="text-xs text-slate-400 md:hidden">{cliente.correoElectronico}</div>
                    </td>
                    <td className="px-4 py-3 text-slate-600 font-mono text-xs">{cliente.numeroIdentificacion}</td>
                    <td className="px-4 py-3 text-slate-600 hidden md:table-cell">{cliente.correoElectronico}</td>
                    <td className="px-4 py-3 text-slate-600 hidden lg:table-cell">{cliente.telefono}</td>
                    <td className="px-4 py-3 text-right">
                      <div className="flex items-center justify-end gap-1">
                        <button onClick={() => openEdit(cliente)}
                                className="p-2 text-slate-400 hover:text-chn-600 hover:bg-chn-50 rounded-lg transition-all">
                          <Pencil className="w-4 h-4" />
                        </button>
                        <button onClick={() => setDeleteTarget(cliente)}
                                className="p-2 text-slate-400 hover:text-red-600 hover:bg-red-50 rounded-lg transition-all">
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <Modal open={modalOpen} onClose={() => setModalOpen(false)}
             title={editing ? 'Editar Cliente' : 'Nuevo Cliente'} wide>
        {error && <div className="bg-red-50 text-red-700 px-4 py-3 rounded-lg text-sm mb-4 border border-red-200">{error}</div>}
        <form onSubmit={handleSubmit} className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Nombre</label>
              <input className="input-field" value={form.nombre} onChange={e => updateForm('nombre', e.target.value)} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Apellido</label>
              <input className="input-field" value={form.apellido} onChange={e => updateForm('apellido', e.target.value)} required />
            </div>
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">No. Identificacion</label>
              <input className="input-field" value={form.numeroIdentificacion} onChange={e => updateForm('numeroIdentificacion', e.target.value)} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Fecha de Nacimiento</label>
              <input type="date" className="input-field" value={form.fechaNacimiento} onChange={e => updateForm('fechaNacimiento', e.target.value)} required />
            </div>
          </div>
          <div>
            <label className="block text-sm font-medium text-slate-600 mb-1">Direccion</label>
            <input className="input-field" value={form.direccion} onChange={e => updateForm('direccion', e.target.value)} required />
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Correo Electronico</label>
              <input type="email" className="input-field" value={form.correoElectronico} onChange={e => updateForm('correoElectronico', e.target.value)} required />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-600 mb-1">Telefono</label>
              <input className="input-field" value={form.telefono} onChange={e => updateForm('telefono', e.target.value)} required />
            </div>
          </div>
          <div className="flex justify-end gap-3 pt-2">
            <button type="button" onClick={() => setModalOpen(false)} className="btn-secondary">Cancelar</button>
            <button type="submit" className="btn-primary" disabled={saving}>
              {saving ? 'Guardando...' : editing ? 'Actualizar' : 'Crear Cliente'}
            </button>
          </div>
        </form>
      </Modal>

      <ConfirmDialog open={!!deleteTarget} onClose={() => setDeleteTarget(null)}
                     onConfirm={handleDelete} loading={deleting}
                     title="Eliminar Cliente"
                     message={`Se eliminara el cliente "${deleteTarget?.nombre} ${deleteTarget?.apellido}" y todas sus solicitudes de prestamo asociadas. Esta accion no se puede deshacer.`} />
    </div>
  );
}
