import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { anularTransferencia, obtenerTodasTransferencias } from '../services/api';

export default function AdminDashboard() {
  const [transferencias, setTransferencias] = useState([]);
  const [filtroEstado, setFiltroEstado] = useState('');
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const cargar = async (estado = filtroEstado) => {
    setError('');
    try {
      const data = await obtenerTodasTransferencias(estado);
      setTransferencias(data);
    } catch (err) {
      setError('No se pudieron cargar las transferencias: ' + err.message);
    }
  };

  useEffect(() => {
    cargar();
  }, []);

  const handleAnular = async (id) => {
    if (!window.confirm(`¿Anular transferencia #${id}? Se enviará a RabbitMQ y Kafka.`)) return;
    try {
      const resp = await anularTransferencia(id);
      setMensaje(resp);
      cargar();
    } catch (err) {
      setError(err.message);
    }
  };

  const cerrarSesion = () => {
    sessionStorage.removeItem('authToken');
    navigate('/login');
  };

  return (
    <div className="container">
      <div className="header-bar">
        <h2>Panel de Administrador — BancoCloud</h2>
        <div className="row">
          <button className="btn-warning" onClick={() => navigate('/admin/rabbitmq')}>Administrar RabbitMQ</button>
          <button className="btn-success" onClick={() => navigate('/admin/kafka')}>Administrar Kafka + Streams</button>
          <button className="btn-secondary" onClick={cerrarSesion}>Cerrar Sesión</button>
        </div>
      </div>

      {mensaje && <div className="alert-ok">{mensaje}</div>}
      {error && <div className="alert-err">{error}</div>}

      <div className="card">
        <div className="header-bar" style={{ marginBottom: 12 }}>
          <h3 style={{ margin: 0 }}>Transferencias Registradas</h3>
          <div className="row">
            <select
              style={{ width: 180, margin: 0 }}
              value={filtroEstado}
              onChange={(e) => {
                setFiltroEstado(e.target.value);
                cargar(e.target.value);
              }}
            >
              <option value="">Todos los estados</option>
              <option value="PENDIENTE">PENDIENTE</option>
              <option value="ANULADA">ANULADA</option>
            </select>
            <button onClick={() => cargar()}>Actualizar</button>
          </div>
        </div>

        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Origen</th>
              <th>Destino</th>
              <th>Monto</th>
              <th>Estado</th>
              <th>Acción</th>
            </tr>
          </thead>
          <tbody>
            {transferencias.length === 0 ? (
              <tr><td colSpan="6">No hay transferencias registradas.</td></tr>
            ) : (
              transferencias.map((tx) => (
                <tr key={tx.id}>
                  <td>{tx.id}</td>
                  <td>{tx.cuentaOrigen}</td>
                  <td>{tx.cuentaDestino}</td>
                  <td>${tx.monto}</td>
                  <td><span className="badge">{tx.estado}</span></td>
                  <td>
                    {tx.estado !== 'ANULADA' && (
                      <button className="btn-danger" onClick={() => handleAnular(tx.id)}>
                        Anular
                      </button>
                    )}
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}