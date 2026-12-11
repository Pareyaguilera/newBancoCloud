import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { decodeJwt, loginApi } from '../services/api';

export default function Login() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState('');
  const [cargando, setCargando] = useState(false);
  const navigate = useNavigate();

  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!username || !password) {
      setError('Por favor, ingresa tu correo y contraseña.');
      return;
    }

    setCargando(true);
    setError('');

    try {
      const response = await loginApi(username, password);
      const token = response.idToken || response.IdToken || response.accessToken;

      if (!token) {
        setError('No se pudo obtener el token de AWS Cognito.');
        return;
      }

      sessionStorage.setItem('authToken', token);
      const payload = decodeJwt(token);
      const grupos = payload['cognito:groups'] || [];
      const esAdmin = grupos.includes('Administrador') || username.toLowerCase().includes('admin');

      navigate(esAdmin ? '/admin/dashboard' : '/cliente/dashboard');
    } catch (err) {
      setError('Credenciales incorrectas o error al conectar con el backend.');
      console.error(err);
    } finally {
      setCargando(false);
    }
  };

  return (
    <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', minHeight: '100vh' }}>
      <form className="card" style={{ width: 400 }} onSubmit={handleSubmit}>
        <h2 style={{ textAlign: 'center', marginTop: 0 }}>BancoCloud - Iniciar Sesión</h2>

        <label><strong>Correo (Usuario Cognito):</strong></label>
        <input
          type="text"
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="ejemplo@correo.com"
        />

        <label><strong>Contraseña:</strong></label>
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="••••••••"
        />

        {error && <div className="alert-err">{error}</div>}

        <button type="submit" disabled={cargando} style={{ width: '100%' }}>
          {cargando ? 'Autenticando con AWS Cognito...' : 'Ingresar'}
        </button>
      </form>
    </div>
  );
}