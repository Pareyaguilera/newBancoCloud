const BASE_URL = 'http://localhost:8080/api';

export function getToken() {
  return sessionStorage.getItem('authToken');
}

export function decodeJwt(token) {
  try {
    const base64 = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(base64));
  } catch {
    return {};
  }
}

async function request(path, { method = 'GET', body, responseType = 'json', auth = true } = {}) {
  const headers = {};
  if (auth) {
    const token = getToken();
    if (token) headers['Authorization'] = `Bearer ${token}`;
  }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json';
  }

  const res = await fetch(`${BASE_URL}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (!res.ok) {
    const errorText = await res.text();
    throw new Error(errorText || `Error HTTP ${res.status}`);
  }

  return responseType === 'text' ? res.text() : res.json();
}

// --- Auth (AWS Cognito) ---
export const loginApi = (username, password) =>
  request('/auth/login', { method: 'POST', body: { username, password }, auth: false });

// --- Transferencias ---
export const crearTransferencia = (datos) =>
  request('/transferencias', { method: 'POST', body: datos, responseType: 'text' });

export const obtenerHistorial = (cuenta) =>
  request(`/transferencias/historial/${encodeURIComponent(cuenta)}`);

export const obtenerTodasTransferencias = (estado = '') =>
  request(`/transferencias/admin/todas${estado ? `?estado=${encodeURIComponent(estado)}` : ''}`);

export const anularTransferencia = (id) =>
  request(`/transferencias/admin/anular/${id}`, { method: 'PUT', responseType: 'text' });

// --- RabbitMQ Admin ---
export const procesarAckRabbit = () =>
  request('/admin/rabbitmq/procesar-ack', { method: 'POST', responseType: 'text' });

export const crearColaRabbit = (name) =>
  request('/admin/rabbitmq/colas', { method: 'POST', body: { name }, responseType: 'text' });

export const eliminarColaRabbit = (name) =>
  request(`/admin/rabbitmq/colas/${encodeURIComponent(name)}`, { method: 'DELETE', responseType: 'text' });

export const crearExchangeRabbit = (name) =>
  request('/admin/rabbitmq/exchanges', { method: 'POST', body: { name }, responseType: 'text' });

export const eliminarExchangeRabbit = (name) =>
  request(`/admin/rabbitmq/exchanges/${encodeURIComponent(name)}`, { method: 'DELETE', responseType: 'text' });

export const crearBindingRabbit = (cola, exchange, routingKey) =>
  request('/admin/rabbitmq/bindings', { method: 'POST', body: { cola, exchange, routingKey }, responseType: 'text' });

// --- Kafka & Kafka Streams Admin ---
export const listarTopicosKafka = () => request('/admin/kafka/topicos');

export const crearTopicoKafka = (datos) =>
  request('/admin/kafka/topicos', { method: 'POST', body: datos, responseType: 'text' });

export const modificarTopicoKafka = (nombre, datos) =>
  request(`/admin/kafka/topicos/${encodeURIComponent(nombre)}`, { method: 'PUT', body: datos, responseType: 'text' });

export const eliminarTopicoKafka = (nombre) =>
  request(`/admin/kafka/topicos/${encodeURIComponent(nombre)}`, { method: 'DELETE', responseType: 'text' });

export const listarConsumerGroupsKafka = () => request('/admin/kafka/consumer-groups');

export const probarDltKafka = () =>
  request('/admin/kafka/test-dlt', { method: 'POST', responseType: 'text' });

export const obtenerMetricasStreams = () => request('/admin/kafka/streams/metricas');