import { useEffect, useState } from 'react';
import api, { unwrap, getErrorMessage } from '../api/api';
import Pagination from '../components/Pagination';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

export default function Notifications() {
  const [notifications, setNotifications] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const res = await api.get('/api/notifications', { params: { page, size: 15 } });
        const data = unwrap(res);
        setNotifications(data.content);
        setTotalPages(data.totalPages);
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [page]);

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Notifications</h1>
          <p className="page-subtitle">View notification history and delivery status</p>
        </div>
      </div>

      {error && <div className="alert alert--error">{error}</div>}

      <div className="card">
        {loading ? (
          <div className="page-loading"><LoadingSpinner /></div>
        ) : notifications.length === 0 ? (
          <p className="empty-state">No notifications found.</p>
        ) : (
          <div className="notification-list">
            {notifications.map((n) => (
              <div key={n.id} className="notification-item">
                <div className="notification-item__header">
                  <Badge variant="info">{n.type?.replace('_', ' ')}</Badge>
                  <Badge variant={n.sent ? 'success' : 'warning'}>
                    {n.sent ? 'Sent' : 'Pending'}
                  </Badge>
                  <span className="text-muted">
                    {n.createdAt ? new Date(n.createdAt).toLocaleString() : ''}
                  </span>
                </div>
                <h3 className="notification-item__subject">{n.subject}</h3>
                <p className="notification-item__message">{n.message}</p>
                <div className="notification-item__meta">
                  <span>To: {n.recipientEmail}</span>
                  {n.sentAt && <span>Sent: {new Date(n.sentAt).toLocaleString()}</span>}
                </div>
              </div>
            ))}
          </div>
        )}
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </div>
    </div>
  );
}
