import { BrowserRouter, Navigate, Route, Routes } from 'react-router-dom';
import Login from './pages/Login';
import ClienteDashboard from './pages/ClienteDashboard';
import AdminDashboard from './pages/AdminDashboard';
import AdminRabbit from './pages/AdminRabbit';
import AdminKafka from './pages/AdminKafka';
import { getToken } from './services/api';

function ProtectedRoute({ children }) {
  return getToken() ? children : <Navigate to="/login" replace />;
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/login" element={<Login />} />
        <Route path="/cliente/dashboard" element={<ProtectedRoute><ClienteDashboard /></ProtectedRoute>} />
        <Route path="/admin/dashboard" element={<ProtectedRoute><AdminDashboard /></ProtectedRoute>} />
        <Route path="/admin/rabbitmq" element={<ProtectedRoute><AdminRabbit /></ProtectedRoute>} />
        <Route path="/admin/kafka" element={<ProtectedRoute><AdminKafka /></ProtectedRoute>} />
        <Route path="*" element={<Navigate to="/login" replace />} />
      </Routes>
    </BrowserRouter>
  );
}