const API_BASE = 'https://chn-prestamos-api.onrender.com/api';

function authHeaders() {
  const token = localStorage.getItem('chn_token');
  return token ? { Authorization: `Bearer ${token}`, 'Content-Type': 'application/json' } : { 'Content-Type': 'application/json' };
}

async function request(method, path, body = null) {
  const options = { method, headers: authHeaders() };
  if (body) options.body = JSON.stringify(body);

  const response = await fetch(`${API_BASE}${path}`, options);

  if (response.status === 401) {
    localStorage.removeItem('chn_token');
    localStorage.removeItem('chn_user');
    window.location.href = '/';
    throw new Error('Sesion expirada');
  }

  if (response.status === 204) return null;

  const data = await response.json();
  if (!response.ok) throw new Error(data.mensaje || 'Error en la solicitud');
  return data;
}

export const authApi = {
  login: (credentials) => request('POST', '/auth/login', credentials),
  register: (data) => request('POST', '/auth/register', data),
};

export const clienteApi = {
  listar: () => request('GET', '/clientes'),
  obtener: (id) => request('GET', `/clientes/${id}`),
  crear: (data) => request('POST', '/clientes', data),
  actualizar: (id, data) => request('PUT', `/clientes/${id}`, data),
  eliminar: (id) => request('DELETE', `/clientes/${id}`),
};

export const solicitudApi = {
  listar: () => request('GET', '/solicitudes'),
  listarPorCliente: (clienteId) => request('GET', `/solicitudes/cliente/${clienteId}`),
  obtener: (id) => request('GET', `/solicitudes/${id}`),
  crear: (data) => request('POST', '/solicitudes', data),
  resolver: (id, data) => request('PUT', `/solicitudes/${id}/resolver`, data),
};

export const prestamoApi = {
  listar: () => request('GET', '/prestamos'),
  listarPorCliente: (clienteId) => request('GET', `/prestamos/cliente/${clienteId}`),
  obtener: (id) => request('GET', `/prestamos/${id}`),
  registrarPago: (data) => request('POST', '/prestamos/pagos', data),
};
