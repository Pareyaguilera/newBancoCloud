import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { crearTransferencia, decodeJwt, getToken, obtenerHistorial } from '../services/api';

export default function ClienteDashboard() {
  const [cuentaOrigen, setCuentaOrigen] = useState('');
  const [cuentaDestino, setCuentaDestino] = useState('');
  const [monto, setMonto] = useState('');
  const [usuarioSub, setUsuarioSub] = useState('cliente-web');
  const [cuentaConsulta, setCuentaConsulta] = useState('');
  const [historial, setHistorial] = useState([]);
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(false);
  const navigate = useNavigate();

  useEffect(() => {
    const token = getToken();
    if (token) {
      const payload = decodeJwt(token);
      setUsuarioSub(payload['cognito:username'] || payload.sub || 'cliente-web');
    }
  }, []);

  const handleTransferir = async (e) => {
    e.preventDefault();
    if (!cuentaOrigen || !cuentaDestino || !monto) {
      setError('Completa cuenta origen, destino y monto.');
      return;
    }

    setCargando(true);
    setError('');
    setMensaje('');

    try {
      const resp = await crearTransferencia({
        cuentaOrigen,
        cuentaDestino,
        monto: Number(monto),
        usuarioSub,
      });
      setMensaje(resp);
      setCuentaConsulta(cuentaOrigen);
      setCuentaOrigen('');
      setCuentaDestino('');
      setMonto('');
    } catch (err) {
      setError(err.message);
    } finally {
      setCargando(false);
    }
  };

  const handleBuscarHistorial = async () => {
    if (!cuentaConsulta) return;
    setError('');
    try {
      const data = await obtenerHistorial(cuentaConsulta);
      setHistorial(data);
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
        <h2>Panel de Cliente — BancoCloud</h2>
        <button className="btn-secondary" onClick={cerrarSesion}>Cerrar Sesión</button>
      </div>

      {mensaje && <div className="alert-ok">{mensaje}</div>}
      {error && <div className="alert-err">{error}</div>}

      <div className="grid-2">
        <form className="card" onSubmit={handleTransferir}>
          <h3>Nueva Transferencia</h3>
          <label>Cuenta Origen (usa <code>999</code> para simular error DLQ)</label>
          <input value={cuentaOrigen} onChange={(e) => setCuentaOrigen(e.target.value)} placeholder="Ej: CTA-1001" />

          <label>Cuenta Destino</label>
          <input value={cuentaDestino} onChange={(e) => setCuentaDestino(e.target.value)} placeholder="Ej: CTA-2002" />

          <label>Monto ($)</label>
          <input type="number" value={monto} onChange={(e) => setMonto(e.target.value)} placeholder="Ej: 550000" />

          <button type="submit" disabled={cargando} style={{ width: '100%' }}>
            {cargando ? 'Enviando...' : 'Realizar Transferencia'}
          </button>
        </form>

        <div className="card">
          <h3>Historial por Cuenta</h3>
          <div className="row">
            <input
              style={{ flex: 1, marginBottom: 0 }}
              value={cuentaConsulta}
              onChange={(e) => setCuentaConsulta(e.target.value)}
              placeholder="Ingresa cuenta origen..."
            />
            <button onClick={handleBuscarHistorial}>Buscar</button>
          </div>

          <table style={{ marginTop: 14 }}>
            <thead>
              <tr>
                <th>ID</th>
                <th>Destino</th>
                <th>Monto</th>
                <th>Estado</th>
              </tr>
            </thead>
            <tbody>
              {historial.length === 0 ? (
                <tr><td colSpan="4">Sin registros consultados.</td></tr>
              ) : (
                historial.map((tx) => (
                  <tr key={tx.id}>
                    <td>{tx.id}</td>
                    <td>{tx.cuentaDestino}</td>
                    <td>${tx.monto}</td>
                    <td><span className="badge">{tx.estado}</span></td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}