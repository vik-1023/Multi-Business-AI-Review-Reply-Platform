import { useEffect, useState } from 'react';
import api, { unwrap, getErrorMessage } from '../api/api';
import { useAuth } from '../context/AuthContext';
import StatCard from '../components/StatCard';
import LoadingSpinner from '../components/LoadingSpinner';

function aggregateStats(statsList) {
  const merged = {
    totalReviews: 0,
    positiveReviews: 0,
    negativeReviews: 0,
    averageRating: 0,
    monthlyTrends: [],
  };

  const trendMap = {};
  let ratingSum = 0;
  let ratingCount = 0;

  statsList.forEach((s) => {
    merged.totalReviews += s.totalReviews || 0;
    merged.positiveReviews += s.positiveReviews || 0;
    merged.negativeReviews += s.negativeReviews || 0;
    if (s.averageRating && s.totalReviews) {
      ratingSum += s.averageRating * s.totalReviews;
      ratingCount += s.totalReviews;
    }
    (s.monthlyTrends || []).forEach((t) => {
      if (!trendMap[t.month]) trendMap[t.month] = { month: t.month, count: 0, avgRating: 0, _sum: 0 };
      trendMap[t.month].count += t.count;
      trendMap[t.month]._sum += t.avgRating * t.count;
    });
  });

  merged.averageRating = ratingCount > 0 ? ratingSum / ratingCount : 0;
  merged.monthlyTrends = Object.values(trendMap)
    .map((t) => ({
      month: t.month,
      count: t.count,
      avgRating: t.count > 0 ? t._sum / t.count : 0,
    }))
    .sort((a, b) => a.month.localeCompare(b.month));

  return merged;
}

export default function Dashboard() {
  const { user } = useAuth();
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [stats, setStats] = useState({
    totalBusinesses: 0,
    totalReviews: 0,
    positiveReviews: 0,
    negativeReviews: 0,
    averageRating: 0,
    aiReplies: 0,
    monthlyTrends: [],
  });

  useEffect(() => {
    const load = async () => {
      setLoading(true);
      setError('');
      try {
        const [bizRes, replyRes] = await Promise.all([
          api.get('/api/businesses', { params: { page: 0, size: 100 } }),
          api.get('/api/replies/stats'),
        ]);

        const businesses = unwrap(bizRes);
        const replyStats = unwrap(replyRes);
        const totalBusinesses = businesses.totalElements;

        let reviewStats;
        if (user?.businessId) {
          const res = await api.get('/api/reviews/stats', {
            params: { businessId: user.businessId },
          });
          reviewStats = unwrap(res);
        } else {
          const bizList = businesses.content || [];
          const statsResults = await Promise.allSettled(
            bizList.map((b) =>
              api.get('/api/reviews/stats', { params: { businessId: b.id } }).then(unwrap)
            )
          );
          const valid = statsResults
            .filter((r) => r.status === 'fulfilled')
            .map((r) => r.value);
          reviewStats = valid.length > 0
            ? aggregateStats(valid)
            : { totalReviews: 0, positiveReviews: 0, negativeReviews: 0, averageRating: 0, monthlyTrends: [] };
        }

        setStats({
          totalBusinesses,
          totalReviews: reviewStats.totalReviews,
          positiveReviews: reviewStats.positiveReviews,
          negativeReviews: reviewStats.negativeReviews,
          averageRating: reviewStats.averageRating,
          aiReplies: replyStats.totalRepliesGenerated || 0,
          monthlyTrends: reviewStats.monthlyTrends || [],
        });
      } catch (err) {
        setError(getErrorMessage(err));
      } finally {
        setLoading(false);
      }
    };
    load();
  }, [user?.businessId]);

  const maxCount = Math.max(...stats.monthlyTrends.map((t) => t.count), 1);

  if (loading) {
    return (
      <div className="page">
        <div className="page-loading"><LoadingSpinner size="lg" /></div>
      </div>
    );
  }

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">Dashboard</h1>
          <p className="page-subtitle">Overview of your review management platform</p>
        </div>
      </div>

      {error && <div className="alert alert--error">{error}</div>}

      <div className="stats-grid">
        <StatCard label="Total Businesses" value={stats.totalBusinesses} icon="🏢" accent="blue" />
        <StatCard label="Total Reviews" value={stats.totalReviews} icon="⭐" accent="purple" />
        <StatCard label="Positive Reviews" value={stats.positiveReviews} icon="👍" accent="green" />
        <StatCard label="Negative Reviews" value={stats.negativeReviews} icon="👎" accent="red" />
        <StatCard label="Avg Rating" value={stats.averageRating.toFixed(1)} icon="📈" accent="orange" />
        <StatCard label="AI Replies" value={stats.aiReplies} icon="🤖" accent="teal" />
      </div>

      <div className="card chart-card">
        <h2 className="card__title">Monthly Review Trends</h2>
        {stats.monthlyTrends.length === 0 ? (
          <p className="empty-state">No trend data available yet.</p>
        ) : (
          <div className="bar-chart">
            {stats.monthlyTrends.map((trend) => (
              <div key={trend.month} className="bar-chart__item">
                <div className="bar-chart__bar-wrapper">
                  <div
                    className="bar-chart__bar"
                    style={{ height: `${(trend.count / maxCount) * 100}%` }}
                    title={`${trend.count} reviews, avg ${trend.avgRating.toFixed(1)}`}
                  />
                </div>
                <span className="bar-chart__label">{trend.month}</span>
                <span className="bar-chart__value">{trend.count}</span>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
