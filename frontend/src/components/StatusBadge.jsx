const statusConfig = {
  EN_PROCESO: { className: 'badge-pending', label: 'En Proceso' },
  APROBADO: { className: 'badge-approved', label: 'Aprobado' },
  RECHAZADO: { className: 'badge-rejected', label: 'Rechazado' },
  ACTIVO: { className: 'badge-active', label: 'Activo' },
  PAGADO: { className: 'badge-paid', label: 'Pagado' },
  VENCIDO: { className: 'badge-rejected', label: 'Vencido' },
};

export default function StatusBadge({ status }) {
  const config = statusConfig[status] || { className: 'badge-pending', label: status };
  return <span className={config.className}>{config.label}</span>;
}
