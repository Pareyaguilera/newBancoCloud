import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import {
  crearBindingRabbit,
  crearColaRabbit,
  crearExchangeRabbit,
  eliminarColaRabbit,
  eliminarExchangeRabbit,
  procesarAckRabbit,
} from '../services/api';

export default function AdminRabbit() {
  const [nombreCola, setNombreCola] = useState('');
  const [nombreExchange, setNombreExchange] = useState('');
  const [bindCola, setBindCola] = useState('');
  const [bindExchange, setBindExchange] = useState('');
  const [routingKey, setRoutingKey] = useState('');
  const [logs, setLogs] = useState([]);
  const navigate = useNavigate();

  const agregarLog = (texto, esError = false) => {
    const hora = new Date().toLocaleTimeString();
    setLogs((prev) => [{ hora, texto, esError }, ...prev]);
  };

  const ejecutar = async (fn) => {
    try {
      const resp = await fn();
      agregarLog(resp, false);
    } catch (err) {
      agregarLog(err.message, true);
    }
  };

  return (
    <div className="container">
      <div className="header-bar">
        <h2>Administración Clúster RabbitMQ</h2>
        <button className="btn-secondary" onClick={() => navigate('/admin/dashboard')}>Volver al Panel</button>
      </div>

      <div className="grid-2">
        <div className="card">
          <h3>Colas (Queues)</h3>
          <input
            value={nombreCola}
            onChange={(e) => setNombreCola(e.target.value)}
            placeholder="Nombre de la cola (ej: notificaciones.queue)"
          />
          <div className="row">
            <button onClick={() => ejecutar(() => crearColaRabbit(nombreCola))}>Crear Cola</button>
            <button className="btn-danger" onClick={() => ejecutar(() => eliminarColaRabbit(nombreCola))}>
              Eliminar Cola
            </button>
          </div>
        </div>

        <div className="card">
          <h3>Exchanges</h3>
          <input
            value={nombreExchange}
            onChange={(e) => setNombreExchange(e.target.value)}
            placeholder="Nombre del exchange (ej: auditoria.exchange)"
          />
          <div className="row">
            <button onClick={() => ejecutar(() => crearExchangeRabbit(nombreExchange))}>Crear Exchange</button>
            <button className="btn-danger" onClick={() => ejecutar(() => eliminarExchangeRabbit(nombreExchange))}>
              Eliminar Exchange
            </button>
          </div>
        </div>

        <div className="card">
          <h3>Crear Binding</h3>
          <input value={bindCola} onChange={(e) => setBindCola(e.target.value)} placeholder="Cola destino" />
          <input value={bindExchange} onChange={(e) => setBindExchange(e.target.value)} placeholder="Exchange origen" />
          <input value={routingKey} onChange={(e) => setRoutingKey(e.target.value)} placeholder="Routing Key" />
          <button onClick={() => ejecutar(() => crearBindingRabbit(bindCola, bindExchange, routingKey))}>
            Vincular (Binding)
          </button>
        </div>

        <div className="card">
          <h3>Gestión de Mensajes (ACK Manual)</h3>
          <p>Consume y confirma manualmente el siguiente mensaje pendiente en la cola de transferencias.</p>
          <button className="btn-success" onClick={() => ejecutar(procesarAckRabbit)}>
            Procesar Siguiente Mensaje (ACK)
          </button>
        </div>
      </div>

      <div className="card">
        <h3>Consola de Respuestas RabbitMQ</h3>
        {logs.length === 0 ? (
          <p>Aún no hay operaciones ejecutadas.</p>
        ) : (
          logs.map((l, i) => (
            <div key={i} className={l.esError ? 'alert-err' : 'alert-ok'}>
              <strong>[{l.hora}]</strong> {l.texto}
            </div>
          ))
        )}
      </div>
    </div>
  );
}