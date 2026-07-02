import { useEffect, useState } from 'react';
import { useParams, Link } from 'react-router-dom';
import api, { unwrap, getErrorMessage } from '../api/api';
import StatCard from '../components/StatCard';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

export default function BusinessProfile() {
  const { id } = useParams();
  const [profile, setProfile] = useState(null);
  const [dashStats, setDashStats] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      try {
        const [profileRes, statsRes] = await Promise.all([
          api.get(`/api/businesses/${id}/profile`),
          api.get(`/api/businesses/${id}/dashboard-stats`),
        ]);
        setProfile(unwrap(profileRes));
        setDashStats(unwrap(statsRes));
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [id]);

  if (loading) {
    return (
      <div className="page">
        <div className="page-loading"><LoadingSpinner size="lg" /></div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page">
        <div className="alert alert--error">{error}</div>
        <Link to="/businesses" className="btn btn--ghost">← Back to Businesses</Link>
      </div>
    );
  }

  const reviewStats = dashStats?.reviewStats || {};
  const aiStats = dashStats?.aiReplyStats || {};

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <Link to="/businesses" className="back-link">← Businesses</Link>
          <h1 className="page-title">{profile.businessName}</h1>
          <p className="page-subtitle">
            <Badge>{profile.industryType?.replace('_', ' ')}</Badge>
            {profile.brandTone && (
              <Badge variant="info">{profile.brandTone}</Badge>
            )}
          </p>
        </div>
      </div>

      <div className="stats-grid stats-grid--4">
        <StatCard label="Total Reviews" value={reviewStats.totalReviews ?? 0} icon="⭐" />
        <StatCard label="Pending" value={reviewStats.pendingReviews ?? 0} icon="⏳" />
        <StatCard label="Replied" value={reviewStats.repliedReviews ?? 0} icon="✅" />
        <StatCard label="Avg Rating" value={(reviewStats.averageRating ?? 0).toFixed(1)} icon="📈" />
      </div>

      <div className="profile-grid">
        <div className="card">
          <h2 className="card__title">Business Details</h2>
          <dl className="detail-list">
            <div className="detail-list__item">
              <dt>Email</dt>
              <dd>{profile.email || '—'}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Phone</dt>
              <dd>{profile.phoneNumber || '—'}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Website</dt>
              <dd>
                {profile.website ? (
                  <a href={profile.website} target="_blank" rel="noreferrer">{profile.website}</a>
                ) : '—'}
              </dd>
            </div>
            <div className="detail-list__item">
              <dt>Address</dt>
              <dd>{profile.address || '—'}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Country</dt>
              <dd>{profile.country || '—'}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Language</dt>
              <dd>{profile.language || '—'}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Auto Reply</dt>
              <dd>
                <Badge variant={profile.autoReplyEnabled ? 'success' : 'default'}>
                  {profile.autoReplyEnabled ? 'Enabled' : 'Disabled'}
                </Badge>
              </dd>
            </div>
            <div className="detail-list__item">
              <dt>Created</dt>
              <dd>{profile.createdAt ? new Date(profile.createdAt).toLocaleDateString() : '—'}</dd>
            </div>
          </dl>
        </div>

        <div className="card">
          <h2 className="card__title">AI Reply Statistics</h2>
          <dl className="detail-list">
            <div className="detail-list__item">
              <dt>Total Generated</dt>
              <dd>{aiStats.totalRepliesGenerated ?? 0}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Approved</dt>
              <dd>{aiStats.approvedReplies ?? 0}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Pending Approval</dt>
              <dd>{aiStats.pendingApproval ?? 0}</dd>
            </div>
            <div className="detail-list__item">
              <dt>Rejected</dt>
              <dd>{aiStats.rejectedReplies ?? 0}</dd>
            </div>
          </dl>
        </div>
      </div>
    </div>
  );
}
