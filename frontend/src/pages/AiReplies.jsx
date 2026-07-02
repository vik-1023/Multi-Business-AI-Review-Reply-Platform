import { useEffect, useState } from 'react';
import api, { unwrap, getErrorMessage } from '../api/api';
import { useAuth } from '../context/AuthContext';
import Modal from '../components/Modal';
import Pagination from '../components/Pagination';
import LoadingSpinner from '../components/LoadingSpinner';
import Badge from '../components/Badge';

const BRAND_TONES = ['FRIENDLY', 'PROFESSIONAL', 'LUXURY', 'CASUAL', 'FORMAL'];

const statusVariant = (status) => {
  const map = { GENERATED: 'warning', APPROVED: 'success', REJECTED: 'danger', POSTED: 'info' };
  return map[status] || 'default';
};

export default function AiReplies() {
  const { user } = useAuth();
  const [replies, setReplies] = useState([]);
  const [businesses, setBusinesses] = useState([]);
  const [reviews, setReviews] = useState([]);
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(0);
  const [filterBusinessId, setFilterBusinessId] = useState('');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [generateOpen, setGenerateOpen] = useState(false);
  const [generateForm, setGenerateForm] = useState({
    reviewId: '',
    businessId: '',
    tone: 'PROFESSIONAL',
    language: 'en',
  });
  const [actionLoading, setActionLoading] = useState(null);
  const [generating, setGenerating] = useState(false);
  const [loadingReviews, setLoadingReviews] = useState(false);

  const fetchBusinesses = async () => {
    try {
      const res = await api.get('/api/businesses', { params: { page: 0, size: 100 } });
      const data = unwrap(res);
      const list = data.content || [];
      setBusinesses(list);
      return list;
    } catch {
      return [];
    }
  };

  const fetchReviewsForBusiness = async (businessId) => {
    if (!businessId) {
      setReviews([]);
      return [];
    }
    setLoadingReviews(true);
    try {
      const res = await api.get('/api/reviews', {
        params: { businessId: Number(businessId), page: 0, size: 100, sort: ['reviewDate', 'desc'] },
      });
      const data = unwrap(res);
      const list = data.content || [];
      setReviews(list);
      return list;
    } catch {
      setReviews([]);
      return [];
    } finally {
      setLoadingReviews(false);
    }
  };

  const fetchReplies = async () => {
    setLoading(true);
    try {
      const params = { page, size: 10 };
      if (filterBusinessId) params.businessId = Number(filterBusinessId);
      const res = await api.get('/api/replies/history', { params });
      const data = unwrap(res);
      setReplies(data.content);
      setTotalPages(data.totalPages);
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchBusinesses();
  }, []);

  useEffect(() => {
    fetchReplies();
  }, [page, filterBusinessId]);

  const openGenerate = async () => {
    setError('');
    setSuccess('');
    let list = businesses;
    if (list.length === 0) {
      list = await fetchBusinesses();
    }
    const defaultBusinessId = user?.businessId || list[0]?.id || '';
    const reviewList = await fetchReviewsForBusiness(defaultBusinessId);
    setGenerateForm({
      reviewId: reviewList[0]?.id ? String(reviewList[0].id) : '',
      businessId: defaultBusinessId ? String(defaultBusinessId) : '',
      tone: 'PROFESSIONAL',
      language: 'en',
    });
    setGenerateOpen(true);
  };

  const handleBusinessChange = async (businessId) => {
    setGenerateForm((p) => ({ ...p, businessId, reviewId: '' }));
    const reviewList = await fetchReviewsForBusiness(businessId);
    if (reviewList[0]?.id) {
      setGenerateForm((p) => ({ ...p, businessId, reviewId: String(reviewList[0].id) }));
    }
  };

  const handleGenerate = async (e) => {
    e.preventDefault();
    if (!generateForm.reviewId) {
      setError('Please select a review');
      return;
    }
    setGenerating(true);
    setError('');
    setSuccess('');
    try {
      await api.post('/api/replies/generate', {
        reviewId: Number(generateForm.reviewId),
        tone: generateForm.tone,
        language: generateForm.language,
      });
      setSuccess('AI reply generated successfully');
      setGenerateOpen(false);
      setGenerateForm({ reviewId: '', businessId: '', tone: 'PROFESSIONAL', language: 'en' });
      fetchReplies();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setGenerating(false);
    }
  };

  const handleApprove = async (id) => {
    setActionLoading(id);
    setError('');
    try {
      await api.post(`/api/replies/${id}/approve`);
      setSuccess('Reply approved');
      fetchReplies();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setActionLoading(null);
    }
  };

  const handleReject = async (id) => {
    setActionLoading(id);
    setError('');
    try {
      await api.post(`/api/replies/${id}/reject`);
      setSuccess('Reply rejected');
      fetchReplies();
    } catch (err) {
      setError(getErrorMessage(err));
    } finally {
      setActionLoading(null);
    }
  };

  return (
    <div className="page">
      <div className="page-header">
        <div>
          <h1 className="page-title">AI Replies</h1>
          <p className="page-subtitle">Generate, review, and manage AI-powered responses</p>
        </div>
        <button type="button" className="btn btn--primary" onClick={openGenerate}>
          + Generate Reply
        </button>
      </div>

      <div className="card filters-card">
        <div className="filters">
          <div className="form-group">
            <select
              value={filterBusinessId}
              onChange={(e) => { setFilterBusinessId(e.target.value); setPage(0); }}
            >
              <option value="">All Businesses</option>
              {businesses.map((b) => (
                <option key={b.id} value={b.id}>{b.businessName}</option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {error && <div className="alert alert--error">{error}</div>}
      {success && <div className="alert alert--success">{success}</div>}

      <div className="card">
        {loading ? (
          <div className="page-loading"><LoadingSpinner /></div>
        ) : replies.length === 0 ? (
          <p className="empty-state">No AI replies yet. Generate your first reply.</p>
        ) : (
          <div className="reply-history">
            {replies.map((reply) => (
              <div key={reply.id} className="reply-card">
                <div className="reply-card__header">
                  <div className="reply-card__meta">
                    <span className="reply-card__id">Reply #{reply.id}</span>
                    <span className="text-muted">Review #{reply.reviewId}</span>
                    <Badge variant={statusVariant(reply.status)}>{reply.status}</Badge>
                    {reply.tone && <Badge variant="info">{reply.tone}</Badge>}
                  </div>
                  <span className="text-muted">
                    {reply.createdAt ? new Date(reply.createdAt).toLocaleString() : ''}
                  </span>
                </div>
                <p className="reply-card__text">{reply.replyText}</p>
                <div className="reply-card__footer">
                  {reply.generatedBy && (
                    <span className="text-muted">By: {reply.generatedBy}</span>
                  )}
                  {reply.status === 'GENERATED' && (
                    <div className="reply-card__actions">
                      <button
                        type="button"
                        className="btn btn--sm btn--success"
                        disabled={actionLoading === reply.id}
                        onClick={() => handleApprove(reply.id)}
                      >
                        {actionLoading === reply.id ? '...' : 'Approve'}
                      </button>
                      <button
                        type="button"
                        className="btn btn--sm btn--danger"
                        disabled={actionLoading === reply.id}
                        onClick={() => handleReject(reply.id)}
                      >
                        Reject
                      </button>
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
        <Pagination page={page} totalPages={totalPages} onPageChange={setPage} />
      </div>

      <Modal
        isOpen={generateOpen}
        onClose={() => setGenerateOpen(false)}
        title="Generate AI Reply"
      >
        <form onSubmit={handleGenerate}>
          <div className="form-group">
            <label htmlFor="genBusinessId">Business *</label>
            <select
              id="genBusinessId"
              value={generateForm.businessId}
              onChange={(e) => handleBusinessChange(e.target.value)}
              required
            >
              <option value="">Select business</option>
              {businesses.map((b) => (
                <option key={b.id} value={b.id}>{b.businessName}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="genReviewId">Review *</label>
            {loadingReviews ? (
              <p className="text-muted">Loading reviews...</p>
            ) : (
              <select
                id="genReviewId"
                value={generateForm.reviewId}
                onChange={(e) => setGenerateForm((p) => ({ ...p, reviewId: e.target.value }))}
                required
              >
                <option value="">Select review</option>
                {reviews.map((r) => (
                  <option key={r.id} value={r.id}>
                    #{r.id} — {r.customerName} ({r.rating}★) — {r.reviewText?.slice(0, 40)}
                  </option>
                ))}
              </select>
            )}
            {!loadingReviews && reviews.length === 0 && generateForm.businessId && (
              <p className="text-muted" style={{ fontSize: '0.875rem', marginTop: '0.25rem' }}>
                No reviews for this business. Add a review first.
              </p>
            )}
          </div>

          <div className="form-group">
            <label htmlFor="genTone">Tone</label>
            <select
              id="genTone"
              value={generateForm.tone}
              onChange={(e) => setGenerateForm((p) => ({ ...p, tone: e.target.value }))}
            >
              {BRAND_TONES.map((t) => (
                <option key={t} value={t}>{t}</option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label htmlFor="genLanguage">Language</label>
            <input
              id="genLanguage"
              value={generateForm.language}
              onChange={(e) => setGenerateForm((p) => ({ ...p, language: e.target.value }))}
              placeholder="en"
            />
          </div>

          <div className="form-actions">
            <button type="button" className="btn btn--ghost" onClick={() => setGenerateOpen(false)}>
              Cancel
            </button>
            <button
              type="submit"
              className="btn btn--primary"
              disabled={generating || !generateForm.reviewId}
            >
              {generating ? 'Generating...' : 'Generate'}
            </button>
          </div>
        </form>
      </Modal>
    </div>
  );
}
