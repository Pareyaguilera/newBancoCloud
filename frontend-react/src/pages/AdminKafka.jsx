import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  crearTopicoKafka,
  eliminarTopicoKafka,
  listarConsumerGroupsKafka,
  listarTopicosKafka,
  modificarTopicoKafka,
  obtenerMetricasStreams,
  probarDltKafka,
} from '../services/api';

export default function AdminKafka() {
  const [topicos, setTopicos] = useState([]);
  const [groups, setGroups] = useState([]);
  const [metricas, setMetricas] = useState({ estado: 'CARGANDO', montoPorCuenta: {}, conteoPorTipo: {} });
  const [form, setForm] = useState({ nombre: '', particiones: 3, replicas: 3, retencionMs: '604800000' });
  const [mensaje, setMensaje] = useState('');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const cargarTodo = async () => {
    setError('');
    try {
      const [t, g, m] = await Promise.all([
        listarTopicosKafka(),
        listarConsumerGroupsKafka(),
        obtenerMetricasStreams(),
      ]);
      setTopicos(t);
      setGroups(g);
      setMetricas(m);
    } catch (err) {
      setError('Error al consultar Kafka: ' + err.message);
    }
  };

  useEffect(() => {
    cargarTodo();
  }, []);

  const handleCrear = async (e) => {
    e.preventDefault();
    setError('');
    try {
      const resp = await crearTopicoKafka({
        nombre: form.nombre,
        particiones: Number(form.particiones),
        replicas: Number(form.replicas),
        retencionMs: form.retencionMs,
      });
      setMensaje(resp);
      setForm({ nombre: '', particiones: 3, replicas: 3, retencionMs: '604800000' });
      cargarTodo();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleModificar = async (topico) => {
    const nuevasParticiones = window.prompt(
      `Nuevas particiones para '${topico.nombre}' (actual: ${topico.particiones}, solo permite aumentar):`,
      String(topico.particiones)
    );
    if (nuevasParticiones === null) return;

    const nuevaRetencion = window.prompt(
      `Nueva retención en ms para '${topico.nombre}' (actual: ${topico.retentionMs}):`,
      String(topico.retentionMs)
    );
    if (nuevaRetencion === null) return;

    try {
      const resp = await modificarTopicoKafka(topico.nombre, {
        particiones: Number(nuevasParticiones),
        retencionMs: nuevaRetencion,
      });
      setMensaje(resp);
      cargarTodo();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleEliminar = async (nombre) => {
    if (!window.confirm(`¿Eliminar el tópico '${nombre}'?`)) return;
    try {
      const resp = await eliminarTopicoKafka(nombre);
      setMensaje(resp);
      cargarTodo();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleTestDlt = async () => {
    try {
      const resp = await probarDltKafka();
      setMensaje(resp);
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="container">
      <div className="header-bar">
        <h2>Administración Apache Kafka & Kafka Streams</h2>
        <div className="row">
          <button onClick={cargarTodo}>Refrescar Todo</button>
          <button className="btn-warning" onClick={handleTestDlt}>Simular Error (Enviar a DLT)</button>
          <button className="btn-secondary" onClick={() => navigate('/admin/dashboard')}>Volver al Panel</button>
        </div>
      </div>

      {mensaje && <div className="alert-ok">{mensaje}</div>}
      {error && <div className="alert-err">{error}</div>}

      {/* Métricas en tiempo real de Kafka Streams */}
      <div className="card">
        <div className="header-bar" style={{ marginBottom: 10 }}>
          <h3 style={{ margin: 0 }}>Kafka Streams — Métricas en Tiempo Real</h3>
          <span className={`badge ${metricas.estado === 'RUNNING' ? 'badge-ok' : 'badge-err'}`}>
            Estado: {metricas.estado}
          </span>
        </div>

        <div className="grid-2">
          <div>
            <strong>Monto acumulado por cuenta de origen:</strong>
            <ul>
              {Object.entries(metricas.montoPorCuenta || {}).length === 0 ? (
                <li>Sin transferencias procesadas aún.</li>
              ) : (
                Object.entries(metricas.montoPorCuenta).map(([cuenta, total]) => (
                  <li key={cuenta}><code>{cuenta}</code>: <strong>${total}</strong></li>
                ))
              )}
            </ul>
          </div>
          <div>
            <strong>Conteo por tipo de evento:</strong>
            <ul>
              {Object.entries(metricas.conteoPorTipo || {}).length === 0 ? (
                <li>Sin eventos contabilizados aún.</li>
              ) : (
                Object.entries(metricas.conteoPorTipo).map(([tipo, cantidad]) => (
                  <li key={tipo}><code>{tipo}</code>: <strong>{cantidad}</strong></li>
                ))
              )}
            </ul>
          </div>
        </div>
      </div>

      {/* Formulario creación de tópicos */}
      <form className="card" onSubmit={handleCrear}>
        <h3>Crear Nuevo Tópico</h3>
        <div className="grid-2">
          <div>
            <label>Nombre del tópico</label>
            <input
              value={form.nombre}
              onChange={(e) => setForm({ ...form, nombre: e.target.value })}
              placeholder="Ej: auditoria-pagos"
              required
            />
          </div>
          <div>
            <label>Retención (ms)</label>
            <input
              value={form.retencionMs}
              onChange={(e) => setForm({ ...form, retencionMs: e.target.value })}
            />
          </div>
          <div>
            <label>Particiones</label>
            <input
              type="number"
              min="1"
              value={form.particiones}
              onChange={(e) => setForm({ ...form, particiones: e.target.value })}
            />
          </div>
          <div>
            <label>Factor de Replicación (máx. 3 brokers)</label>
            <input
              type="number"
              min="1"
              max="3"
              value={form.replicas}
              onChange={(e) => setForm({ ...form, replicas: e.target.value })}
            />
          </div>
        </div>
        <button type="submit">Crear Tópico</button>
      </form>

      {/* Tabla de tópicos */}
      <div className="card">
        <h3>Tópicos Activos en el Clúster</h3>
        <table>
          <thead>
            <tr>
              <th>Nombre</th>
              <th>Particiones</th>
              <th>Réplicas</th>
              <th>Retención (ms)</th>
              <th>Política</th>
              <th>Acciones</th>
            </tr>
          </thead>
          <tbody>
            {topicos.map((t) => (
              <tr key={t.nombre}>
                <td><strong>{t.nombre}</strong></td>
                <td>{t.particiones}</td>
                <td>{t.factorReplicacion}</td>
                <td>{t.retentionMs}</td>
                <td>{t.cleanupPolicy}</td>
                <td className="row">
                  <button className="btn-warning" onClick={() => handleModificar(t)}>Modificar</button>
                  <button className="btn-danger" onClick={() => handleEliminar(t.nombre)}>Eliminar</button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      {/* Consumer Groups */}
      <div className="card">
        <h3>Consumer Groups Activos</h3>
        <div className="row">
          {groups.length === 0 ? (
            <span>Sin grupos activos.</span>
          ) : (
            groups.map((g) => <span key={g} className="badge">{g}</span>)
          )}
        </div>
      </div>
    </div>
  );
}